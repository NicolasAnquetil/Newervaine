# Newervaine parser

Java to FamixJava parser (#19), written from the documentation in `../docs`. Slices #48 and #50: the pipeline
(command line, JDT front end, Fame model, JSON/MSE writers) and the Packages. Slice #50 adds the types (declared
and library stubs) and the source anchors of declared types; methods, attributes, variables and associations come later.

## Build and run

Needs a JDK 25 (Gradle toolchain) and, offline, the dependencies cached in `~/.m2` / `~/.gradle`.

```
cd parser
./gradlew --offline build
./gradlew --offline run --args="--source src/test/resources/examples/01-basic-class --output /tmp/x.json"
./gradlew --offline run --args="--source src/test/resources/examples/01-basic-class --format mse --output /tmp/x.mse"
```

Options: `--source <dir>` (repeatable), `--classpath <path>` (path-separated jars and directories),
`--java <level>` (default 21), `--root <dir>` (project root, default the current directory: the file names of
source anchors are relative to it; every source directory must be under it), `--format json|mse` (default json), `--output <file>`.

Usage errors (unknown option or Java level, missing source directory, unknown format) print a message on stderr
and exit with status 2. JDT errors in the analysed sources are reported on stderr and do not stop the run.

## Output notes

- The output is deterministic: Fame keeps its elements in a HashSet (identity-hash order, so ids changed between
  runs); `model/OrderedRepository` keeps insertion order instead (the ids). Fame's exporter still walks a HashSet
  copy, so the writers put the elements back in id order (`output/SerialOrderClient`).
- Fame does not export a boolean that is false: `isStub=false` is absent from the JSON/MSE. Moose reads an absent
  boolean as false.
- Fame's exporters close the stream they are given; `ModelWriter.write` closes it.

## Layout

- `src/main/java/newervaine/Main.java`, `Options.java`: command line.
- `frontend/`: `SourceParser`, JDT batch parse with bindings; JDT errors go to stderr, parsing continues.
- `model/`: `FamixModel` (Fame repository with the FamixJava metamodel, one `SourceLanguage`, package lookup),
  `ModelBuilder` (compilation unit to entities), `TypeResolver` (JDT type binding to type entity: declared types
  and library stubs, one entity per type, found by binding key), `TypeDeclarationVisitor` (declared types and their
  anchors), `ReferencedTypesVisitor` (the library types referenced by names, variables, methods, primitive types,
  implicit superclasses), `SourceAnchors` (`IndexedFileAnchor`s: UTF-8 byte positions from 1, `endPos` inclusive).
- `output/`: `ModelWriter` interface, `JsonWriter`, `MseWriter` (Fame exporters). Add a format by implementing
  `ModelWriter` and registering it in `ModelWriter.forFormat`.
- `src/test/resources/examples/0N-*`: Java sources of the worked examples in `../docs/examples`.
  Tests check the Packages, the Types (declared and stubs) and the type anchors of each; the rows of the other
  entities are for later slices.
- `libs/`: jars of FameJava and of the FamixJava model classes.

## Types and stubs (#50)

- Kinds: Class, Interface, Enum, AnnotationType, Exception (a class whose superclass chain reaches
  `java.lang.Throwable`), ParametricClass / ParametricInterface for generic ones (TypeParameters later). A record
  gets no entity (nor its members, nor a stub for references to it): one warning per record on stderr, until Record
  is added to Famix (decision on #19). A library type gets its real kind from its binding.
- Containers: top-level type in a package (`parentPackage` and `typeContainer`; an Enum only `typeContainer`; an
  AnnotationType `parentPackage` and `annotationTypesContainer`); member type in the enclosing type. TODO (methods
  slice): the container of local and anonymous classes is the enclosing method; it stays unset until then.
- Stubs: `isStub`, package nested and stub, no visibility, no modifiers; primitive types and `void` are stubs
  without container. The implicit superclass (`Object`, `java.lang.Enum`) is referenced like a written one.
- Unresolved types (absent from the classpath): a stub is created, named from the source (matching single-type
  import, or the qualified name written, else no package and no container), kind from the use: `implements X`
  Interface; `throws`, `catch`, `throw new X()` Exception; any other use, `extends X` included, Class. Type arguments of an unresolved generic
  type (`Missing<A>`) are not handled yet (generics slice).
- Unresolved names are keyed by the name written or imported: without a classpath `Foo` (no import) and `lib.Foo`
  for the same missing type can give two stubs, and `a.B.C` is split as package `a.B`, name `C`. The kind does not
  depend on the order of the uses: Exception, then Interface, then Class (an import is a Class-only use).
- Anonymous classes: `_Anonymous(Super)`; the anchor of one created by `new X() { ... }` runs from `new`; the anchor
  of the body of an enum constant is the whole constant, from its first annotation or its name to the closing brace
  of the body (a choice made here, the docs do not cover it). It is a Class (JDT says `isEnum()` for it).
- Anchors: `fileName` relative to the project root (`--root`); none on packages and stubs.

## The jars in `libs/`

Built from upstream sources by `libs/build-libs.sh [FameJava checkout] [VerveineJ checkout]` (plain `javac`,
Java 21 bytecode; only VerveineJ's generated model folder is taken, never its extractor). The commit ids are in
the jar names. Rerun it when the model classes are regenerated upstream, and update the names in `build.gradle.kts`.

## Gradle

Wrapper 9.6.1 (the first versions to run on Java 25). Dependencies: `org.eclipse.jdt.core` 3.48.0 (`mavenLocal()`
before `mavenCentral()`), the `libs/` jars (not the `-sources` one), JUnit 5 and Jackson (tests only, to check the JSON).
