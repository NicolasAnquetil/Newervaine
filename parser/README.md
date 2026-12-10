# Newervaine parser

Java to FamixJava parser (#19), written from the documentation in `../docs`. Slices #48, #50, #52, #54, #56, #58, #60 and #62: the pipeline
(command line, JDT front end, Fame model, JSON/MSE writers) and the Packages; the types (declared and library stubs)
and their source anchors; the methods, attributes and variables; the structural associations (Inheritance,
Implementation, EntityTyping, Import) and the exceptions of the methods; the Access, Invocation and Reference; the
generics (TypeParameter, Parametric*, Concretization); the annotations and the comments; the stored metrics (#62).

Architecture overview: [../README.md](../README.md#parser-architecture).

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
source anchors are relative to it; every source directory must be under it), `--format json|mse` (default json), `--anchor assoc|entity` (default assoc: the associations get a source anchor
as well as the named entities; entity: only the named entities, as VerveineJ's default), `--output <file>`.

Usage errors (unknown option or Java level, missing source directory, unknown format or anchor setting) print a message on stderr
and exit with status 2. JDT errors in the analysed sources are reported on stderr and do not stop the run.

## Output notes

- The output is deterministic: Fame keeps its elements in a HashSet (identity-hash order, so ids changed between
  runs); `model/OrderedRepository` keeps insertion order instead (the ids). Fame's exporter still walks a HashSet
  copy, so the writers put the elements back in id order (`output/SerialOrderClient`).
- Fame does not export a boolean that is false: `isStub=false` is absent from the JSON/MSE. Moose reads an absent
  boolean as false.
- Fame's JSON printer escapes only `"` and `\\` in a string: a newline, a tab or any other control character (a
  multi-line string value) would be written raw, which is invalid JSON. `output/StrictJsonPrinter` extends it and
  escapes them (`\n`, `\r`, `\t`, `\b`, `\f`, else `\u00XX`); everything else is Fame's. MSE needs nothing: its strings
  may hold line breaks.
- Fame's exporters close the stream they are given; `ModelWriter.write` closes it.

## Layout

- `src/main/java/newervaine/Main.java`, `Options.java`: command line.
- `frontend/`: `SourceParser`, JDT batch parse with bindings; JDT errors go to stderr, parsing continues.
- `model/`: `FamixModel` (Fame repository with the FamixJava metamodel, one `SourceLanguage`, package lookup),
  `ModelBuilder` (compilation unit to entities), `TypeResolver` (JDT type binding to type entity: declared types
  and library stubs, one entity per type, found by binding key), `MemberResolver` (JDT method and field bindings to
  Methods, Attributes, EnumValues, Initializers and variables, declared and stub, one entity per binding key),
  `TypeDeclarationVisitor` (declared types and their anchors), `MemberDeclarationVisitor` (declared methods,
  attributes, variables, `this` / `super`, their anchors, the container of local and anonymous classes),
  `AssociationVisitor` (extends `MemberDeclarationVisitor`: the structural associations and exceptions of what it
  declares) and `Associations` (creates them; keeps the ones that target an unresolved type until the stubs exist),
  `ReferencedTypesVisitor` (the library types referenced by names, variables, methods, primitive types, implicit
  superclasses; the stub methods and attributes), `SourceAnchors` (`IndexedFileAnchor`s: UTF-8 byte positions from 1,
  `endPos` inclusive), `DeclaredEntities` (the entity a declaration node declared), `AnnotationVisitor`
  (AnnotationInstances and their attributes), `CommentAttacher` (Comments), `MetricsVisitor` (cyclomaticComplexity, numberOfStatements).
- `output/`: `ModelWriter` interface, `JsonWriter`, `MseWriter` (Fame exporters). Add a format by implementing
  `ModelWriter` and registering it in `ModelWriter.forFormat`.
- `src/test/resources/examples/0N-*`: Java sources of the worked examples in `../docs/examples`.
  Tests check the Packages, the Types (declared and stubs), the Methods, Initializers, Attributes, EnumValues,
  AnnotationTypeAttributes, Parameters, LocalVariables and ImplicitVariables (declared and stubs) and their anchors,
  and the Inheritance, Implementation, EntityTyping and Import rows (H, L, E, G) with their anchors and the exceptions
  of the methods (`ExampleAssociationsTest`, `AssociationRulesTest`), and the Access, Invocation and Reference rows
  (X, I, R) with their anchors (`ExampleAssociationsTest`, `BehaviourRulesTest`), the TypeParameters, the Parametric*
  rows and the Concretizations (`ExampleTypesTest`, `ExampleAssociationsTest`, `GenericsRulesTest`), the annotation
  instances, their attributes and the comments (`ExampleAnnotationsTest`, `AnnotationRulesTest`, `CommentRulesTest`), the stored metrics
  (`ExampleMetricsTest`, `MetricRulesTest`).
- `libs/`: jars of FameJava and of the FamixJava model classes.

## Types and stubs (#50)

- Kinds: Class, Interface, Enum, AnnotationType, Exception (a class whose superclass chain reaches
  `java.lang.Throwable`), ParametricClass / ParametricInterface for generic ones (their TypeParameters: see Generics). A record
  gets no entity (nor its members, nor a stub for references to it): one warning per record on stderr, until Record
  is added to Famix (decision on #19). A library type gets its real kind from its binding.
- Containers: top-level type in a package (`parentPackage` and `typeContainer`; an Enum only `typeContainer`; an
  AnnotationType `parentPackage` and `annotationTypesContainer`); member type in the enclosing type; local and
  anonymous class in the enclosing method or `<Initializer>` (see Members).
- Stubs: `isStub`, package nested and stub, no visibility, no modifiers; primitive types and `void` are stubs
  without container. The implicit superclass (`Object`, `java.lang.Enum`) is referenced like a written one.
- Unresolved types (absent from the classpath): a stub is created, named from the source (matching single-type
  import, or the qualified name written, else no package and no container), kind from the use: `implements X`
  Interface; `throws`, `catch`, `throw new X()` Exception; any other use, `extends X` included, Class. An unresolved generic
  type (`Missing<A>`) is generic: see Generics.
- Unresolved names are keyed by the name written or imported: without a classpath `Foo` (no import) and `lib.Foo`
  for the same missing type can give two stubs, and `a.B.C` is split as package `a.B`, name `C`. The kind does not
  depend on the order of the uses: Exception, then Interface, then Class (a single-type or static import is a Class-only
  use; `import lib.*;` with nothing from `lib` on the classpath names a package, no type stub).
- Anonymous classes: `_Anonymous(Super)`; the anchor of one created by `new X() { ... }` runs from `new`; the anchor
  of the body of an enum constant is the whole constant, from its first annotation or its name to the closing brace
  of the body (a choice made here, the docs do not cover it). It is a Class (JDT says `isEnum()` for it).
- An anonymous class is found by its declaration node (`TypeResolver.declaredOf`), so every visitor gets the same entity.
  When JDT gives it no binding (the diamond of an unresolved type, `new LinkedHashMap<>() { }`; a body in a lambda whose
  target type does not resolve), it is built from the declaration: `_Anonymous(<type written>)`, a Class, its members
  owned by the entity, its supertype named from the source like an unresolved type. A type written in a body JDT did not
  resolve (no binding) is looked up as Java does (as written when qualified or imported by a single-type import, else the
  package of the unit, the on-demand imports, `java.lang`) through JDT binding keys when the stubs are created
  (`TypeLookup`), per compilation unit: the type found is the entity (no duplicate next to `java.lang.IllegalStateException`), else it is named
  from the source like an unresolved type; a primitive type by its name.
- Anchors: `fileName` relative to the project root (`--root`); none on packages and stubs.

## Members and variables (#52)

Entities: Methods (a constructor is a Method named after its class; no default constructor), `<Initializer>`s,
Attributes (one per declarator), EnumValues, AnnotationTypeAttributes, Parameters, LocalVariables, ImplicitVariables.
Everything comes from the pages of `../docs`; the choices below are the points the pages leave open.

- Method: signature with simple type names, `", "` separator, type variables by name, type arguments, arrays and
  varargs written (`m(List<String>, int...)`; rendered from the binding, so `Map<String,Integer>` written without
  a space is `Map<String, Integer>`); visibility from the modifiers, `public` for a non-private interface method;
  `isAbstract` for `abstract` and for an interface method without body; `isClassSide`, `isFinal`, `isSynchronized`;
  `kind` `default` for a default method, no other kind. A generic method (or constructor) is a ParametricMethod (its TypeParameters: see Generics). Implicit modifiers are those the language defines, as for interface members (G20):
  a constructor of an enum is `private` (JLS 8.9.2).
- `<Initializer>`: at most one static and one instance per type, created at the first field initializer of that
  kind; no anchor, no visibility, signature `<Initializer>()`. An initialization block is its own Initializer
  (`isInitializationBlock`, `isClassSide` for `static`), anchored from `static` or `{` to `}`.
  An enum constant is not a field initializer (choice made here: the docs do not cover it). The enum gets a
  static `<Initializer>` only when a constant's arguments or body hold something that needs an owner (an anonymous
  class, a lambda, a local variable...); that Initializer is then the owner. A plain `A` or `B(1)` creates nothing.
- Attributes: modifiers `isClassSide`, `isFinal`, `isTransient`, `isVolatile`, `visibility`; fields of an interface
  or annotation type are `public static final`. In `int a, b;` each declarator is an Attribute anchored from the
  start of the declaration (first modifier or type) to the end of its declarator, the `;` included for the last one
  (choice made here: the docs do not cover the anchor of one declarator among several). An EnumValue is anchored on the whole constant, as the body of an
  enum constant (same choice).
- Parameters: anchor from the type to the name. LocalVariables, with the catch parameters, the lambda parameters,
  the variables of `for`, of `try` resources and pattern variables: owned by the enclosing method, or by the
  `<Initializer>` or Initializer block when in a field initializer or a block; anchor from the type to the end of the
  declarator (the initializer included, not the `;`); an implicitly typed lambda parameter, only its name; the
  declarators after the first one start at the shared type. `isFinal` is the `final` written (not the implicit
  one of a multi-catch).
- ImplicitVariables: one `this` and one `super` per method where the keyword is written (`this.x`, `Outer.this`,
  `super.m()`, `super::m`, `Iface.super.m()`), anchored on the keyword of its first occurrence in the method. The
  constructor calls `this(...)` and `super(...)` are not uses of the variables: no ImplicitVariable for them.
- Stubs: the methods, constructors (`new X(...)`, `super(...)`), fields and enum constants of library types used by
  the code (calls, field accesses, method references), in their stub type: `isStub`, `isClassSide` from the binding,
  nothing else. The signature is the one of the library declaration (`add(E)` for `list.add("a")`, not the argument
  types at the call site; docs/traits/TCanBeStub.md, decision on #19), so all the uses of a method share one stub.
  None for the `length` of an array.
- Members of unresolved types (no classpath): the stub type exists (see Types), and a stub is made from each use
  through a variable or the type name: `x.go(1)`, `Bar.go()`, `new Bar(4)` (a constructor `Bar(int)`), `x.field`,
  `Bar.CONST`. The signature is the name and the argument types at the call site: the simple name for a resolved
  type, for an unresolved type its simple name, `?` for an argument whose type is unknown (an unresolved call).
  `isClassSide` when the use goes through the type name (a name with no binding is a type name when it starts with
  an upper case letter), also if another use is through a variable. One stub per (type, signature) or (type, name).
  The owner type is the one written for the variable (the package JDT gives is ignored: the import rule of the
  Types applies); none for a call without receiver, for a chain through an unresolved result (`a.b().c()`),
  nor for `super(...)` of an unresolved superclass.
- Local and anonymous classes: `typeContainer` is the method that encloses them (G37). In a field initializer it is
  the `<Initializer>` (static or instance) of the type that declares the field; in an initialization block, that
  block's Initializer; in an enum constant, the static `<Initializer>` of the enum. A local class's own field
  initializers belong to its own `<Initializer>`, not to the enclosing method.
- Variables are found by binding key (`MemberResolver.variableOf`), a lambda parameter whose interface does not
  resolve by its declaration node (`variableDeclaredBy`). `AssociationVisitor` (#54) extends
  `MemberDeclarationVisitor`, calls `super.visit` first, then uses `currentBehaviour()` (the owner) and
  `MemberResolver`; the Access / Invocation / Reference slice does the same (`implicitVariable(keyword)`).
- Records and what they contain have no entity (as for the types).

## Structural associations (#54)

`AssociationVisitor` runs in place of `MemberDeclarationVisitor` (one pass); `Associations` builds the entities. The
rules come from the pages (Inheritance, Implementation, EntityTyping, Import, TWithExceptions, IndexedFileAnchor);
the points the pages leave open are the choices below. No `previous` / `next` (the examples do not write them).
The behavioural slice (Access, Invocation, Reference, #56, below) adds its associations inside `AssociationVisitor` /
`Associations`, not in a third visitor subclass.

Rules for every association built from an expression or an inferred type (this slice and the next):
- An expression or inferred type whose type binding is null or recovered gives no association: an explicit branch with
  a comment (a designed case), never a null pointer. An unresolved type is named from the source (the type written,
  the creation `new Unk()`), never from a recovered binding. A union or intersection written type has no name: no
  association.
- Invalid source (an `implements` of a class, a `throws` of a non-throwable, an `extends` of something that cannot be
  extended) is reported by one line on stderr, `file:line: message`, like a JDT problem, and skipped.
- The helpers that name an unresolved type from the source (`writtenName`, `unresolvedOwner`, `namesUnresolvedType`)
  are in `TypeResolver`.

- Inheritance: `extends` of a class, one per super-interface of an interface, anchored on the type as written (type
  arguments and qualified name included). A class without `extends` has an implicit one to `java.lang.Object` and an
  enum to `java.lang.Enum`, with no anchor; no implicit one for an interface. `new C() { }`: Inheritance to C;
  `new I() { }`: Implementation to I and the implicit Inheritance to Object. The body of an enum constant is an
  anonymous class of its enum: Inheritance to the enum, no anchor (choice made here: nothing is written; the docs do not
  cover it).
- Implementation: `implements` of a class. An enum that implements an interface gives nothing: Enum has no
  `TCanImplement`, so the metamodel has no end (docs/entities/Enum.md).
- EntityTyping, from the type as written (the anchor): attributes (one per declarator, each with its own EntityTyping
  and anchor), parameters, local variables (try resources, for variables, pattern variables), catch parameters,
  lambda parameters, annotation type attributes, the return type of methods (`void` is the
  PrimitiveType `void`). Not for constructors (G10), `<Initializer>` and ImplicitVariables. An EnumValue is typed by
  its enum, with no anchor (nothing is written, like the implicit Inheritance; choice made here, the page gives the
  property but no rule). `var`: typed by the inferred type, anchored on `var` (LocalVariable.md does not say; the
  type counts as written); JDT gives `Object` for a `var` whose initializer does not resolve, so the inferred type is
  trusted only if the initializer (the iterated expression for a for-each) resolves; else `var x = new Unk();` is typed
  by the stub `Unk` (the creation type) and `var y = lib.make();` is not typed. An implicitly typed lambda parameter is
  typed by its inferred type like `var`, anchored on the parameter name (choice made here; no typing if there is
  no inferred type). A multi-catch parameter has no single written type (`typing` holds one): no typing; its types
  are in `caughtExceptions`. Arrays and varargs (`int[]`, `String...`): typed by the element type, the anchor is the
  type node (`int[]` for an array, `String` for `String... xs`); no page says what to do (PrimitiveType.md only says
  there is no array entity), this is the choice made here.
- A parameterized use (`List<String>`, `Box<Integer>`) gives the Parametric* association to the generic type, anchored
  with its type arguments (see Generics); a use of a type variable (`T value`, `R other`) is typed by its TypeParameter.
  A type with no entity (type of a record) gives no association.
- Import: one per import declaration and per top-level class, interface or enum of the file (G28; a record has no
  entity, an annotation type is not a `TWithImports`), anchored on the whole `import ...;`, the same range for each type.
  Imported entity: the imported type; for `import p.*;` the Package `p` (a stub, unless the analysed code declares
  it); for a static import (`import static X.m;`, `import static X.*;`) the type `X`, as Import.md says the
  metamodel has no property for `static` and an Attribute is not importable, and `m` stands for all its overloads
  (choice made here: the Method is not used). The reason: the name of a static import can denote several overloads, a
  field and a member type at once, and an Attribute is not importable, so no single entity stands for it, while the
  declaring type is always one importable entity; for a nested member (`import static java.util.Map.Entry.comparingByKey;`)
  it is the nested type (`Entry`). An import of an annotation type gives nothing: `AnnotationType` is not a
  `TImportable`.
- Exceptions: `declaredExceptions` from `throws` (constructors included), `caughtExceptions` from each type of a
  `catch` (each alternative of a multi-catch), `thrownExceptions` from the static type of the expression of each
  `throw` (`throw e;` throws the type of `e`). They belong to the method, constructor or `<Initializer>` that owns the
  code: a lambda body counts for the enclosing method (Method.md), a method of an anonymous class for itself. A type
  variable is its TypeParameter (`throws X`, `throw e` with `e` of type `X`). An unresolved name in a `throw` is an Exception stub (like in
  `throws` and `catch`). A name whose stub has another kind than a `throws` or an `implements` needs
  (invalid source) is reported on stderr and gives no association.
- Unresolved supertypes and types (absent from the classpath): the association is created at the end of the run, once
  the stubs exist (`ModelBuilder.finish`), so a stub has the kind all its uses give.

## Behavioural associations (#56)

Access, Invocation and Reference are created in `AssociationVisitor` (`Associations` builds them). The owner of each
(accessor, sender, referencer) is the current behaviour: the method; a lambda body counts for the enclosing method
(G39); a field initializer for the `<Initializer>` of its type. Nothing is read from the pages beyond the rules below;
the points they leave open are the choices. No `previous` / `next`.

- Access (accessor, candidates = one variable, `isWrite`): every use of an attribute (declared or stub), parameter, local
  variable, enum value, and each use of `this` / `super` (an Access to the ImplicitVariable, G9: `this.x` gives one to
  `this` and one to `x`; `super.m()`, `super.x`, `super::m` one to `super` (and `super.x = 1` is one write Access to `x` and one read Access to `super`); not the calls `this(...)` / `super(...)`).
  A declaration is not an access. Writes: the target of an assignment of any operator (`x += 1` is one Access, write: Access.md says
  the metamodel cannot mark read and write), the operand of `++` / `--`, a local variable declared with an
  initializer (G40), a field with an initializer (G16: from the `<Initializer>`, the Access is anchored on the declarator
  name). A read has `isWrite` false, set (an unset one is "unknown" in Famix). Only the name directly assigned is a
  write (`a.b = 1` writes `b`, reads `a`; `arr[i] = 1` reads `arr`). An enum constant is not a field initializer, so it
  makes no Access (see above). The variable of an enhanced `for` is written by the loop (like G40): one write Access
  from the method, anchored on the name in the header. `Outer.this` is the `this` ImplicitVariable of the current method
  (the metamodel has one per method, not one per enclosing class): the Access is to it, and `Outer.this.m()` has it as
  receiver. Anchor: the variable name at the use (`this` / `super`: the keyword).
  The `candidates` / `variable` naming: the model jar names the end `candidates` (a collection); there is exactly one.
- Invocation (sender, receiver, signature, candidates = exactly one method, G22): method calls, `super.m()`,
  constructor calls `new X(...)`, and the written `this(...)` / `super(...)` (the implicit `super()` is not one, G17). The
  candidate is the method the compiler resolves (`super.m()`: the one found from the superclass); the signature is its
  signature (`X()` for `new X()`, `add(E)` for a library method, G15). Receiver (G30/G31): the variable (`x.m()`,
  `this.f.m()`: the field `f`), `this`, `super`, or the type written (`Type.m()`); none for `m()`, for `new X()` and the
  constructor calls, and for a call on the result of another call or on a parenthesized or cast expression (no entity
  is written). Anchor: the call node, from the receiver to the closing `)`; `new X()`: the class name as written (the
  anchor of its Reference); `this(...)` / `super(...)`: from the keyword to the `)`, the `;` excluded.
  Anonymous classes (G42): `new C(args) { }` invokes the constructor of the superclass `C` that matches (found in the
  declared constructors of `C` by parameter types); `new I() { }` none. A class with no declared constructor has
  no default-constructor entity (G17), so `new X()`, `super(...)` and the constructor of an anonymous class give no
  Invocation then (the Reference of `new X()` remains). `values()` and `valueOf` of an enum are not declared: none.
- Reference (referencer, referredEntity): `new X()` to X, an anonymous `new Runnable() { }` to the supertype written
  (both from Reference.md, decisions on #18). Reference.md defines a Reference as an entity "manipulated as a
  variable", with the examples "a class passed as a parameter" and "a static method invoked on a class"; from that
  these cases are included (one Reference per use, anchored on the type as written, `pkg.Foo` whole): `Foo.m()` (the
  page's own example), `Foo.CONST` (a static member through the type name, same reasoning) and `Foo.class` /
  `int.class` (the class as a value). Excluded, each for its reason: casts, `instanceof`, type arguments and bounds
  (they use the type to type something, like the declaration of `bObject` that Reference.md says is not a
  Reference); `throws` and `catch` (already in the exception relations); `Foo::m` and `Foo::new` (the page says a Method
  cannot be referred to, and nothing says the type `Foo` is, so nothing is made).
- Stubs: invocations and accesses of library members use the stubs `MemberResolver` makes from the binding. A member of
  an unresolved type uses the call-site stub (`x.go(1)`, `Bar.stat()`, `new Unk(2)`, `w.f`), looked up at the end of the
  run (`ModelBuilder.finish`), like the associations to unresolved types. An expression that does not resolve (a call
  with no receiver, a chain through an unresolved result, a lowercase unknown name) gives no association. JDT often
  gives no type to `x` in an unresolved `x.f` when `x` is a parameter (the binding of the parts of a qualified name is
  unreliable): no Access to the stub then (for a field `w.f` it works).
- No entity, so no association: the `length` of an array, the members of a record (and the record itself), a method of
  an array.
- Annotations are not visited by the association visitor, so a constant used as an annotation value, or as the
  default value of an annotation type member, makes no Access (see Annotations and comments, #1163). Enum constant arguments (`A(1)`) do not invoke the enum constructor: a documented gap (the pages do not say).
- The Parametric variants (`ParametricInvocation`, `ParametricReference`) are in Generics.

## Generics (#58)

The rules come from the pages (TypeParameter, Concretization, the Parametric* entities, TBounded, decisions on #18);
the points they leave open are the choices below.

- TypeParameter: made with its generic entity (`TypeResolver.declareTypeParameters`, called for a generic type and by
  `MemberResolver.method` for a generic method or constructor), one per binding key, so declared and stub generics
  (`List`'s `E`) are treated alike: `genericEntity` and `typeContainer` the generic entity, `isStub` iff it is,
  anchor (declared ones) from the name to the end of the last bound (`MemberDeclarationVisitor`). `upperBound`: the
  first written bound (`T extends A & B`: the metamodel has one bound only, so `A`; the others are lost; a bound that
  is a type parameter or a parameterized type is the TypeParameter or the generic type), `Object` when unbounded.
  An unresolved first bound is the stub of the missing type, set once it exists.
- A type variable has no type entity but its TypeParameter: `T value`, `R other`, `T[]` give an EntityTyping to it, a
  `throws X` or `throw e` an exception that is the TypeParameter. Casts and `instanceof` give nothing, as before.
- A use of a parameterized type gives the Parametric* variant to the generic entity, with exactly one Concretization
  per type parameter of the target, in order; if one argument has no entity (type of a record, unresolvable) or the
  number of arguments differs from the number of parameters (invalid source), the association is plain, with no
  Concretization (never fewer than the parameters): EntityTyping, Inheritance (`extends`, anonymous class of a class),
  Implementation, Reference (`new Box<Integer>()`, `new Comparator<String>() { }`), and the Invocation of a generic
  method. A raw use (`List raw`), the implicit superclass (`Enum<E>`: nothing is written) and the static call of a
  method of a generic class (`Box.make()`) stay plain. The constructor of `new Box<Integer>()` is a plain Invocation
  (the constructor is not generic).
- Concretization: `typeParameter`, `typeArgument`, `triggeringAssociation`, anchored on the argument as written
  (the whole wildcard for `? extends X`). The argument is a type; a type variable is its TypeParameter; a wildcard its
  bound (`? extends X` and `? super X`: `X`), `Object` for `?`; an array its element type (as for typings); an
  unresolved type its stub. No anchor when nothing is written: the diamond `new Box<>()` (the arguments are the
  inferred ones) and an inferred method type argument. `Map<String, int[]>` gives `V` by `int` (a consequence of
  the array-by-element rule above).
- A nested argument (`Map<String, List<Integer>>`): the outer Concretization has the generic `List`; a second
  ParametricEntityTyping to `List`, anchored on `List<Integer>`, carries `E` by `Integer`. The page does not say what it
  types: a typed entity has only one typing (`typing` is a single-valued property), so that EntityTyping has no
  `typedEntity`. It is made for any outer association (also `extends HashMap<String, List<Integer>>`), recursively, and only for a
  nested argument written in the source: an inferred one (diamond, `var`, inferred method argument) has the generic
  type in the Concretization but no typing, as nothing anchors it.
- Generic method call: the type arguments written (`A.<String>id(x)`) or else the inferred ones of the binding give a
  ParametricInvocation with one Concretization per type parameter of the method. A plain Invocation when an inferred
  argument cannot be resolved (a capture, an intersection or an unresolved type) and for a non generic method.
  `Outer<A>.Inner<B>`: only the arguments of the last segment (`B`) are concretized.
- Unresolved generic types (`Missing<A>`, G24): the stub is a ParametricClass (or ParametricInterface after an
  `implements`) with `T1`, `T2`... (stub, `upperBound` `Object`), as many as the most arguments written for it; the
  use is parametric. An Exception stub is never generic. JDT gives the written name of such a type no binding (and
  no variable binding for a field of that type): the stub is made from the source, the field by its node
  (`MemberResolver.attributeDeclaredBy`). `List<lib.Missing>` is recovered by JDT although `List` resolves:
  `TypeResolver.isUnresolved` looks at the type declaration.
- `Object` for the implicit bounds is found by `AST.resolveWellKnownType` on each unit.

## Annotations and comments (#60)

The rules come from the pages (AnnotationInstance, AnnotationInstanceAttribute, AnnotationType, Comment, TWithComments,
decisions on #18); the points they leave open are the choices below. Made after the other visitors, by
`AnnotationVisitor` and `CommentAttacher`, which find the entity of a declaration node with `DeclaredEntities`
(`MemberDeclarationVisitor.declared()` records them).

- AnnotationInstance: one per annotation among the modifiers of a type (class, interface, enum, annotation type), method
  or constructor, field, enum constant, annotation type element, parameter (catch and lambda parameters too), local
  variable (also in a `for`), and of a package (`package-info.java`: the Package entity of the declared package). A
  declaration of several variables (`@A int a, b;`) gives one instance per variable, all with the range of the one
  annotation. Anchor: the whole `@A(...)`. Marker annotations too. The metamodel allows all of these (every
  `NamedEntity` has `annotationInstances`); not annotated: ImplicitVariables (no source), TypeParameters and type uses
  (`List<@A String>`: no entity, as the page says), modules, the annotations inside a record.
- `annotationType`: the declared AnnotationType, or the stub of a library one (`@Override`, `@Deprecated`, stub
  package `java.lang`). An annotation whose type JDT does not resolve (absent from the classpath: `@Missing`,
  `@lib.Missing(x = 1)`) gets a stub AnnotationType too, named and placed as the other unresolved stubs (the matching
  import, else the name as written); a use as an annotation makes it an AnnotationType, whatever its other uses
  (`UseKind.ANNOTATION`, the highest precedence). Its instances are made once the stubs exist (`Associations.defer`).
- AnnotationInstanceAttribute: one per element-value pair, `annotationTypeAttribute` the declared element or a stub
  (`isStub`, in the stub AnnotationType, one per binding key; for an unresolved annotation type one per element name
  written, `value` for the single-element form); the single-element form `@A(5)` is the element `value`.
  Anchor: the pair (`timeout = 500`), the value alone for `@A(5)`. A pair whose element does not exist in the
  annotation type gives nothing.
- `value` is the source text of the value as written, quotes kept (`500`, `"abc"`, `'c'`, also `"a" + "b"`). Enum
  constants (`RetentionPolicy.RUNTIME`), class literals (`String.class`) and arrays (`{ElementType.METHOD}`) are text
  too, and make no Access or Reference: the decided model (Access / Reference from the AnnotationInstance, `value`
  holding them, arrays as collections) needs `value` as `Object` and AnnotationInstance as a source of associations
  ([moosetechnology/Famix#1163](https://github.com/moosetechnology/Famix/issues/1163)); `value` is a String in the
  model jar. The constants of the values (and the default values of annotation type elements) give no Access either.
- Nested annotations are not represented: no instance for the `@B` in `@A(b = @B)`, and the attribute that holds it
  (or an array holding one: `bs = {@B, @B(x = 2)}`) is not made, the other pairs of `@A` are. A default value
  (`int x() default 1`) is held nowhere (the pages).
- Comment: one per comment of the file (line, block, Javadoc), no `content` (choice, #68: Moose 14 has no such property, the text of a comment is its `sourceText`, derived from its
  anchor), anchor the range of the comment (a line comment: to the end of its line, without the line break), in bytes. The
  entities that hold comments are the ones of `TWithComments`; the pages do not say which entity a comment is
  attached to, so (choices made here): a **Javadoc** goes to the declaration it documents (type, method, field,
  enum constant, annotation type element, initializer, package for `package-info.java`; the first variable of a
  field declaration with several declarators); **any other comment** (line, block, a Javadoc that documents nothing,
  such as one in a method body) that directly precedes a declaration (only whitespace or other comments between them,
  no code; and no code before it on its own line: a trailing `// c` belongs to what precedes it) to that declaration,
  like a Javadoc (a type, method, field, enum constant, initializer...; nothing for a record: dropped); **the others** to the innermost declared type (anonymous classes too), method (initializers and
  initialization blocks too), attribute, enum value or annotation type element whose declaration contains it, never
  to a parameter or a local variable (a comment in a lambda that initializes a local is on the method), else to the
  Package of the file (a header before `package`, a trailing comment after the last type).
  The ranges are JDT's: a declaration starts at its Javadoc, so a trailing `// c` after a statement is on the method.
- A record and everything in it are not represented (decision on #19): no entity for the record, for a type nested in
  it (class, interface, enum, annotation type, record, local or anonymous class), for their members, and so no
  annotation, no comment (documenting a member of the record or inside it) and no association. Every visitor skips the
  record subtree, and `DeclaredEntities.inRecord` makes sure an entity is not created for it on the way.
- A comment between the declarators of a field (`int a = 0 /* mid */, /* x */ b = 2;`), or between its type and its name,
  is on the first declarator, as the Javadoc is; one inside the declarator of `b` (`b = /* c */ 2`) is on `b`.
- Invalid source: the run goes on after source errors, so a few cases have a guard that the valid programs never reach:
  an annotation with no binding or an element that does not exist in its annotation type (`@A(5)` when `A` has no
  `value`, `@A(b = 1)` when `A` has no `b`) gives the instance and no attribute for that element (a test pins it).

## Stored metrics (#62)

The rules come from docs/metrics.md (decisions on #18) and the worked examples (their rows are the expected values);
the points they leave open are the choices below. `numberOfConditionals` is never set.

- `numberOfLinesOfCode`: the lines of the source anchor (`SourceAnchors.lineCount`: line breaks `\n`, `\r\n` or a lone
  `\r` plus one; the last line counts without a line break after it), blank and comment lines included (Javadoc is
  outside the anchor). Set on the types with an anchor (class, interface, exception, enum, anonymous class) and on the
  methods, constructors and initialization blocks. Not set on: annotation types (the example shows none on `Retry`; the
  enum is not in the examples and has it, like the other types), attributes, enum values, variables,
  associations, comments, TypeParameters (the examples show it on types and methods only), nor on what has no
  anchor: packages, the `<Initializer>` of the field initializers, stubs.
- `cyclomaticComplexity` on methods and initialization blocks: 1 plus the number of `if` (an `else if` is another `if`),
  `for`, enhanced `for`, `while`, `do`, `catch`, ternary `?:` and `case` labels of a switch statement or expression.
  Choices: each `case` counts one, `default` none; `case 1: case 2:` is two labels, `case 1, 2 ->` one; `&&` and `||`
  do not count (the page says if/while/for, the branches of the statements; classic McCabe would count them).
  Abstract and interface methods: 1.
- `numberOfStatements` on methods and initialization blocks: the JDT statements, nested ones included, except the
  blocks (`{}` is not a statement) and the switch labels (`case`, `default`). So a labeled statement counts for two (the
  label and the statement it labels), an empty `;` for one, a local class declaration for one, a `yield` for one. The
  body of a switch rule written as an expression (`case 1 -> x = 1;`, `case 1 -> "a";`, JDT's implicit `yield`) counts
  one, like `case 1: x = 1;` and an explicit `yield`. Abstract methods: 0.
- Not counted in the enclosing method: what is inside a lambda (body or expression) and an anonymous class; the methods
  of a local or anonymous class count for themselves. A local class declaration is one statement of the enclosing method.
- The `<Initializer>` of the field initializers (and enum constants) has no metric: the example shows none on that row
  (the brief said to decide; the example wins), and what the field initializers and the enum constants hold is counted
  nowhere. An initialization block is a method with an anchor and its code: it has all three metrics.

## The jars in `libs/`

Built from upstream sources by `libs/build-libs.sh [FameJava checkout] [VerveineJ checkout]` (plain `javac`,
Java 21 bytecode; only VerveineJ's generated model folder is taken, never its extractor). The commit ids are in
the jar names. Rerun it when the model classes are regenerated upstream, and update the names in `build.gradle.kts`.

## Gradle

Wrapper 9.6.1 (the first versions to run on Java 25). Dependencies: `org.eclipse.jdt.core` 3.48.0 (`mavenLocal()`
before `mavenCentral()`), the `libs/` jars (not the `-sources` one), JUnit 5 and Jackson (tests only, to check the JSON).

## VerveineJ's tests (#64)

`src/test/java/newervaine/verveinej` ports VerveineJ's tests (class by class, `VerveineJ<Name>Test`), on the sources of
`src/test/resources/verveinej` (copied from VerveineJ's test resources, see its `NOTICE`); `VerveineJModel` runs the parser on one of
them and finds entities by kind and name. `verveinej-tests.md` lists every test with its status. A test that
VerveineJ and the docs disagree on asserts the documented behaviour, with a comment `VerveineJ expected ...`. Choices made
while porting (the docs do not cover them):

- A method JDT gives no binding (invalid source: no return type and not named like its class, `private myMethod() { }`)
  is reported on stderr (`file: method 'm' has no binding (invalid source): built from its declaration`) and built from the
  declaration node: name, modifiers, the signature from the resolved types of its parameters, no return typing, a synthetic
  key (declaring type and signature). Its body is visited as usual (JDT resolves everything inside).
- An anonymous class of an unresolved type (`new Unk(2) { }`) invokes the stub constructor of `Unk`, like `new Unk(2)`.
- In the call-site signature of an unresolved call, an anonymous class argument (`new Patate() { }`) is its written
  supertype (`Canard(Patate)`); a type with no name (capture, intersection) is `?`.
- A library type that is imported has its stub, used or not (`import javax.jws.WebResult;` alone makes the AnnotationType stub).
- Java sources that declare `java.lang` (`String`, `Object`) next to the JDK need `--java 1.7` (JDT refuses them with modules).
- An import of a simple name (`import Name;`, no package: invalid, JDT parses it) is a single-type import like the others: an
  unresolved type of that name is the stub of the name as written. `import static Foo;` (no member) names the type `Foo`.
- A diamond creation (`new HashSet<>()`) whose context JDT cannot infer (the argument of an unresolved call) is bound by JDT
  to a synthetic generic method `<factory>`: the Invocation is of the constructor of the class with the same parameter
  types (plain, as for any constructor).
