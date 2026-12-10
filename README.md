# Newervaine

A new Java to FamixJava importer, written from scratch in two phases:

1. **Documentation** (`docs/`): the FamixJava metamodel described precisely enough to write an importer from it
   alone: one page per entity and per trait, worked examples, the decisions taken on each open point.
2. **Parser** (`parser/`): a Java program that reads Java sources and writes a FamixJava model (JSON or MSE) that
   Moose imports. It was written from the documentation only, never from an existing importer; VerveineJ's tests
   are used as behaviour checks.

## Layout

| Path | Content |
|---|---|
| `docs/README.md` | Index of the documentation, page format, glossary |
| `docs/entities/`, `docs/traits/` | One page per FamixJava entity and trait |
| `docs/examples/` | Worked examples: Java code and the expected entities, associations and anchors |
| `docs/metamodel.md`, `docs/metamodel.json` | Inventory generated from the model classes (`tools/MetamodelInventory.java`) |
| `tools/` | Inventory extraction and documentation coverage check (`DocCoverage.java`) |
| `parser/` | The parser (Gradle project); `parser/README.md` lists every modelling choice, slice by slice |
| `parser/verveinej-tests.md` | VerveineJ's tests, ported: status of each one and the reason for each difference |

## Build and run

Needs a JDK 25 (the Gradle toolchain).

```
cd parser
./gradlew build                      # compile and run the tests
./gradlew installDist                # the command line in build/install/newervaine-parser/bin
build/install/newervaine-parser/bin/newervaine-parser \
    --source <project>/src/main/java --root <project> --classpath <jars> --output model.json
```

Options: `--source <dir>` (repeatable), `--classpath <path>` (path-separated jars and directories), `--java <level>`
(default 21), `--root <dir>` (source anchors are relative to it), `--format json|mse` (default json),
`--anchor assoc|entity` (default assoc; entity leaves the associations without source anchor),
`--output <file>`. Import the file in Moose and set the model's root folder to `--root` to see the source code.

## Parser architecture

### Pipeline

```mermaid
flowchart LR
    CLI["Main<br/>(Options)"] --> SP["SourceParser<br/>JDT batch parse,<br/>bindings resolved"]
    SP -- "each CompilationUnit" --> MB["ModelBuilder.visit<br/>(passes below)"]
    MB --> FM[("FamixModel<br/>Fame repository")]
    SP -- "after the last unit" --> FIN["ModelBuilder.finish<br/>unresolved types,<br/>their members,<br/>deferred associations"]
    FIN --> FM
    FM --> W["ModelWriter<br/>JsonWriter / MseWriter"]
    W --> OUT["model.json / model.mse"]
```

- **`Main`** reads the command line into `Options`, creates an empty `FamixModel`, has `SourceParser` fill it, then
  hands its repository to the `ModelWriter` chosen by `--format`. Usage errors exit with status 2.
- **`frontend/SourceParser`** is the only class that drives Eclipse JDT's parser. It parses every `.java` file under
  the source directories in one `createASTs` batch (so bindings resolve across files), with binding recovery on and
  the classpath and the JDK as environment. JDT errors go to stderr and never stop the run. It also answers, for the
  builder, "which of these qualified names exist?" (`TypeLookup`), used to name the types that do not resolve.
- **`model/FamixModel`** wraps a Fame `Repository` holding the FamixJava metamodel (the model classes in
  `parser/libs/`), the model's single `SourceLanguage` and the package lookup (one entity per package, nested:
  `java.lang` is `lang` in `java`). Its `OrderedRepository` keeps insertion order, so ids are stable.
- **`output/`** wraps Fame's exporters. `SerialOrderClient` replays the elements in id order (Fame walks a
  `HashSet`), so the same sources always give the same file; `StrictJsonPrinter` escapes the control characters that
  Fame's JSON printer writes raw. A new format is one more `ModelWriter`.

### One compilation unit: the passes

`ModelBuilder.visit` runs a fixed sequence of passes on each unit; each relies on the entities the previous ones
created:

| # | Pass | Creates |
|---|---|---|
| 1 | `FamixModel.packageNamed` | The unit's Package |
| 2 | `TypeDeclarationVisitor` | Declared types and their anchors |
| 3 | `AssociationVisitor` (extends `MemberDeclarationVisitor`) | Methods, Attributes, Initializers, EnumValues, Parameters, LocalVariables, ImplicitVariables and their anchors; in the same walk, Inheritance, Implementation, EntityTyping, Import, the exceptions of methods, Access, Invocation, Reference, their Parametric variants and Concretizations |
| 4 | `MetricsVisitor` | `cyclomaticComplexity` and `numberOfStatements` of the behaviours |
| 5 | `ReferencedTypesVisitor` | Stubs: the library types, methods and attributes the code names or uses |
| 6 | `AnnotationVisitor` | AnnotationInstances and their attributes |
| 7 | `CommentAttacher` | Comments, attached to a declaration |

`MemberDeclarationVisitor` keeps the *current behaviour* while it walks, so `AssociationVisitor` knows who accesses,
invokes or references: a lambda counts for its enclosing method, a field initializer for the class's
`<Initializer>`. An Invocation is created on `endVisit`, once its receiver (maybe an ImplicitVariable `this`) exists.

`DeclaredEntities` maps a declaration node back to its entity for the two late passes (annotations, comments).
`SourceAnchors` makes every `IndexedFileAnchor`: UTF-8 byte positions from 1, end inclusive, file name relative to
`--root`.

### Identity: the two resolvers

Every entity made from a JDT binding goes through one of two classes, which guarantee **one entity per element**
across all units:

- **`TypeResolver`**: type binding → type entity, keyed by the binding key of the declaration (`Box<Integer>` and
  `Box` are one entity; primitive types by name). A type from the sources is declared; any other is a **stub**
  (`isStub`, kind from the binding, stub package). It also makes the TypeParameters of generic types.
- **`MemberResolver`**: method and variable bindings → Methods, Attributes, EnumValues, AnnotationTypeAttributes,
  Initializers, Parameters, LocalVariables, ImplicitVariables, keyed by binding key; stub members of library types
  carry the library signature.

The visitors never create a type or a member themselves: they ask the resolvers, so a declaration and its uses, and
every use of the same library method, share one entity.

### Types that do not resolve

Without a complete classpath, JDT returns *recovered* bindings (no package, unreliable key). They are not trusted:

1. the visitors name such a type from the source (a matching import, the qualified name as written, else a lookup
   in compiler order through `TypeLookup`) and record each use (`TypeResolver.unresolved`);
2. `Associations` keeps the associations that target it (`defer`);
3. `ModelBuilder.finish()`, after the last unit, creates the stub types (their kind needs all their uses: a type
   named in `implements` is an interface), then the stub members used on them (`MemberResolver`), then the
   deferred associations.

### Associations

`Associations` is the one factory of associations. It picks the plain or the Parametric variant (a parameterized
target gives a ParametricInheritance, Implementation, EntityTyping, Reference or Invocation, with one Concretization
per type parameter), makes the anchor from the source as written, and creates an association only when its target
has an entity (no Access to an array's `length`, no Invocation of a default constructor).

### Tests

- `parser/src/test/resources/examples/` holds the Java sources of the worked examples of `docs/examples/`; the
  `Example*Test` classes check every row and anchor the documentation shows.
- `*RulesTest`: one focused test per documented rule.
- `newervaine/verveinej/`: VerveineJ's tests, ported (sources in `src/test/resources/verveinej/`, see its NOTICE);
  each difference is classified in `parser/verveinej-tests.md`.

## Where the choices are

- What a model must contain: `docs/` ("decision on #18" marks a settled point).
- What the documentation left open and the parser chose: `parser/README.md`.
- Known differences with VerveineJ: `parser/verveinej-tests.md` and the sub-issues of #70.
