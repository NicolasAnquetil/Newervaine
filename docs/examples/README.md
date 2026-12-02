# Worked examples

Five small Java programs, each with the FamixJava model expected for it. They
are written from the pages of `docs/` alone: whatever the pages do not settle
is marked, never guessed. They are meant to become the first acceptance tests
of the parser (phase 2).

| Example | Exercises |
|---|---|
| [01-basic-class](01-basic-class.md) | package, class, fields, field initializer, constructor, methods, parameter, `this`, accesses, one invocation, stubs, primitive type |
| [02-inheritance-interfaces](02-inheritance-interfaces.md) | interfaces, `extends`, `implements`, abstract class and method, `super`, static call (Invocation and Reference), stubs in nested packages |
| [03-generics](03-generics.md) | generic class and method, bounded type parameter, import, uses of parameterized types (unsettled) |
| [04-annotations-exceptions](04-annotations-exceptions.md) | annotation type, annotation use, exception class, `throws`/`try`/`catch`/`throw`, constructor invocation, `void` |
| [05-lambdas-inner-classes](05-lambdas-inner-classes.md) | static nested, inner, local and anonymous classes, lambda, local variables |

## Format of an example

1. The program: one or two files, each with a package and a path relative to the project root
   (the root of the analysed project is the directory holding the package directories). No comment
   in the programs (so no Comment entity is expected). File text is exactly the code block.
2. Entities: one row per entity, with an id, its entity (linked to its page) and its non-default
   properties as `name=value`. Strings are in backticks. A reference to another entity is its id
   followed by a readable name, `T3 (Counter)`; collections are `[...]`.
3. Associations: same layout (Access, Invocation, EntityTyping, Inheritance, Implementation,
   Reference, Import). Both ends are listed; derived opposites are not repeated.
4. Source anchors: one [IndexedFileAnchor](../entities/IndexedFileAnchor.md) per anchored entity
   with `fileName`, `startPos`, `endPos`.
5. Totals line, then the sections Unsettled and Gaps found.

Id prefixes (only a naming aid): `P` Package, `T` type (class, interface, enum, primitive,
annotation type, type parameter), `M` method (also Initializer), `V` variable (attribute, parameter,
local variable, implicit variable, annotation type attribute), `N` annotation instance and its
attributes, `E` EntityTyping, `X` Access, `I` Invocation, `H` Inheritance, `L` Implementation,
`R` Reference, `G` Import, `S` source anchor. A property equal to its default (false, nil, empty)
is not written; derived properties (`isConstructor`, `isInnerClass`, opposites, ...) are not written.

Positions: byte offsets in the file as written in the code block, `startPos` counting from 1 and
`endPos` the last byte of the element (inclusive), computed by a script on the exact bytes.
All programs are ASCII, so bytes equal characters.

## Markers

- **UNSETTLED: see <page> open question**: the docs list an open question about the metamodel on
  that page (method references in [Reference](../entities/Reference.md), uses of parameterized types in
  [Concretization](../entities/Concretization.md), the format of `value` in
  [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md), what the stored metrics
  count in [metrics](../metrics.md)). The value is left out.
- **Gn**: the docs say nothing needed to write the row. The entry Gn of the list at the end of this
  page says what is missing and from which page; each example's section Gaps found lists the ids it hits. Where a row nevertheless shows a
  value next to a Gn marker, the value is a provisional choice so that the model stays readable;
  it is not a fact of the docs.

## Conventions used by every example

These are choices, not facts: each is a gap of the docs and is listed in the list at the end of this page.

- A `sourceAnchor` spans from the first modifier or annotation of the declaration to its last byte
  (closing `}` or `;`).
- Associations, packages, implicit variables and stubs have no source anchor.
- A type is one entity in the model: every use of `String` points to the same stub.
- Stubs: the entities of the library used by the program (`java.lang.String`, `java.lang.Object`,
  ...), with `isStub=true`; their packages are stubs too, nested (`java` > `lang`), and only the
  members the program uses exist.
- The unnamed package would be the Package named `<default-package>`; every example declares a
  package, so none uses it.
- Stored metrics (`numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`,
  `cyclomaticComplexity`) are left out everywhere: [metrics](../metrics.md) leaves what they count
  open. They are marked UNSETTLED on Class and Method rows only.
- The order of associations (`previous` / `next`) is not written.

## Gaps found by the examples

Each gap is something the docs do not say and an example needed. Gn is the marker used in the examples.

- **G1**: Which byte range a `sourceAnchor` covers for each entity (modifiers, annotations, comments, body, closing `;` included or not). Provisional convention used here: from the first modifier or annotation (else the first token of the declaration) to the last byte of the declaration (closing `}` or `;`); a parameter from its type to its name; a type parameter from its name to the end of its bound; a local variable from its type to the end of its initializer, without the `;`. Missing from: [IndexedFileAnchor](../entities/IndexedFileAnchor.md), [TSourceEntity](../traits/TSourceEntity.md).
- **G2**: Whether associations (Access, Invocation, EntityTyping, Inheritance, Implementation, Reference, Import, ...) have a `sourceAnchor` and which range it covers; none is written here. Missing from: [TAssociation](../traits/TAssociation.md), [TSourceEntity](../traits/TSourceEntity.md).
- **G3**: Whether a Package has a `sourceAnchor` (it spans several files); none is written here. Missing from: [Package](../entities/Package.md).
- **G4**: The value of `encoding` of an anchor (and whether it is set); not written here. Missing from: [TFileAnchor](../traits/TFileAnchor.md).
- **G5**: Whether one entity per type is shared by all uses in the model (one `String` for every typing); written that way here. Missing from: [README](../README.md) / [Type](../entities/Type.md).
- **G6**: Whether entities are linked to a SourceLanguage entity (and to which instance); none is written here. Missing from: [SourceLanguage](../entities/SourceLanguage.md), [TSourceEntity](../traits/TSourceEntity.md).
- **G7**: Which properties a stub carries beyond `name`, `isStub` and its container: the source reveals nothing else about a library entity (visibility, modifiers, typing of its members, its superclass); only what the use shows is written. Also which package a stub belongs to (taken from the fully qualified name or the import) and whether stub methods get a `signature`. Missing from: [TCanBeStub](../traits/TCanBeStub.md).
- **G8**: Whether a top-level class sets both `parentPackage` and `typeContainer` (the package) or only one; both are written here. Missing from: [Class](../entities/Class.md), [Type](../entities/Type.md).
- **G9**: When an ImplicitVariable `this` / `super` entity exists (only when written in the source? for every method?) and whether using `this.f` also creates an Access to the ImplicitVariable; here one ImplicitVariable per method for each of `this`/`super` written, and no Access to it. Missing from: [ImplicitVariable](../entities/ImplicitVariable.md), [Access](../entities/Access.md).
- **G10**: Whether a constructor has no `typing` or a typing to a type named `void`; the docs accept both. No typing written here. Missing from: [Method](../entities/Method.md).
- **G11**: Which range an implicit variable or an Initializer anchor covers (they have no text in the source); none written. Missing from: [ImplicitVariable](../entities/ImplicitVariable.md), [Initializer](../entities/Initializer.md).
- **G12**: The entity kind of a library stub (Class, Interface, Exception, Enum, ...): the analysed source rarely shows it (`Serializable` follows from `implements`; `String`, `Object`, `Number`, `Runnable`, `IllegalStateException` do not). The kind written is the one a reader knows from the library. Missing from: [TCanBeStub](../traits/TCanBeStub.md), [Class](../entities/Class.md), [Interface](../entities/Interface.md).
- **G13**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
- **G14**: Whether a PrimitiveType such as `int` is a stub (`isStub`) and what its `typeContainer` is; neither is written here. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [TCanBeStub](../traits/TCanBeStub.md).
- **G15**: The text of a `signature`: simple or qualified type names, the separator between parameter types, how type variables and type arguments are written (`pick(R)`?), and the `signature` of an Invocation of a constructor (`new X()`). Missing from: [THasSignature](../traits/THasSignature.md), [Invocation](../entities/Invocation.md).
- **G16**: The `signature`, `visibility` and `typing` of an Initializer, whether one Initializer covers all field initializers of a class (static ones separately?), and whether `int count = 0` makes it write `count` (an Access). Missing from: [Initializer](../entities/Initializer.md).
- **G17**: Whether a class with no declared constructor gets an (implicit) default constructor Method, and whether an implicit `super()` call is an Invocation; none is written here. Missing from: [Method](../entities/Method.md), [Invocation](../entities/Invocation.md).
- **G18**: Whether a class without `extends` clause gets an Inheritance to `java.lang.Object` (and whether such a stub is then created); none is written here. Missing from: [Inheritance](../entities/Inheritance.md).
- **G19**: Whether an interface method without body is `isAbstract`. Missing from: [Interface](../entities/Interface.md), [Method](../entities/Method.md).
- **G20**: The `visibility` of an interface method without modifier (implicitly public, JLS 9.4): `'public'` as in the language, or unset as written in the source? Missing from: [Interface](../entities/Interface.md), [THasVisibility](../traits/THasVisibility.md).
- **G21**: Whether a stub method used through `Type.m()` is `isClassSide` (static): the call suggests it, the source does not state it. Missing from: [TCanBeStub](../traits/TCanBeStub.md), [TCanBeClassSide](../traits/TCanBeClassSide.md).
- **G22**: Whether the candidates of `super.toString()` also list overriding methods of subclasses of `Object` in the model (here: only the stub `Object.toString()`), and whether `Dog.name()` itself is a candidate. Missing from: [Invocation](../entities/Invocation.md).
- **G23**: Whether a stub `Object` must exist when only `super.toString()` uses it, and what `Animal`'s superclass is (the call implies `Object`). Missing from: [Inheritance](../entities/Inheritance.md), [TCanBeStub](../traits/TCanBeStub.md).
- **G24**: Whether the stub `java.util.List`, known only from `List<T>`, is an Interface or a ParametricInterface (with a stub TypeParameter `E`): the source of the program does not reveal that it is generic. Missing from: [ParametricInterface](../entities/ParametricInterface.md), [TCanBeStub](../traits/TCanBeStub.md).
- **G25**: The container (`typeContainer`) of a TypeParameter, and whether a TypeParameter is a stub; none written. Missing from: [TypeParameter](../entities/TypeParameter.md).
- **G26**: When `kind` (`getter`, `setter`, `constant`) is set; no criterion is given, so none is set here. Missing from: [THasKind](../traits/THasKind.md).
- **G27**: Whether the implicit bound `Object` of an unbounded type parameter (`R`) is recorded as `upperBound`; none written. Missing from: [TypeParameter](../entities/TypeParameter.md).
- **G28**: Which type is the `importingEntity` of an Import when the file declares several types (here `Box`, the first one, is written): the metamodel has no compilation unit. Missing from: [Import](../entities/Import.md).
- **G29**: Which entity (and which container) stands for `void` as a method result: a type named `void`, but its entity class is not named; written as `void` of unknown entity type. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [Method](../entities/Method.md).
- **G30**: The `receiver` of an invocation without explicit receiver such as `work()` (the implicit variable `this`? unset?). Missing from: [Invocation](../entities/Invocation.md), [TInvocation](../traits/TInvocation.md).
- **G31**: The `receiver` of an invocation `new B()` of a constructor (the class B? unset?). Missing from: [Invocation](../entities/Invocation.md).
- **G32**: Where the default value of an annotation element is stored: no property (stated in the docs), so it is lost. Missing from: [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md).
- **G33**: Whether an AnnotationInstanceAttribute has a `sourceAnchor` and its range (`times = 3`? `3`?); none written. Missing from: [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md).
- **G34**: Whether an AnnotationInstance's anchor covers the `@` and the parentheses; here `@Retry(times = 3)` (also: the annotated Method's anchor is written to start at the annotation, per the provisional convention). Missing from: [AnnotationInstance](../entities/AnnotationInstance.md).
- **G35**: The catch parameter `e` of `catch (IllegalStateException e)`: which entity (Parameter, LocalVariable) and container; none written (`caughtExceptions` lists types, not variables). Missing from: [Parameter](../entities/Parameter.md), [LocalVariable](../entities/LocalVariable.md).
- **G36**: Whether `JobException()` implicitly calls `super()` (an Invocation to the stub constructor `Exception()`), and whether `throw new JobException()` adds anything beyond the Invocation and `thrownExceptions`; none written. Missing from: [Invocation](../entities/Invocation.md), [TWithExceptions](../traits/TWithExceptions.md).
- **G37**: Where a local class lives: the docs only say an extractor can set the container of a class to a method for anonymous classes and that there is no property for local classes; `typeContainer` = the method is written here. Missing from: [Class](../entities/Class.md).
- **G38**: The `name` of an anonymous class (Famix recognises one by a digits-only name or a name matching `*_anonymous_*`, but never says which name is given). Missing from: [Type](../entities/Type.md).
- **G39**: Which behavioural entity is the accessor / sender of an access or invocation inside a lambda body (there is no lambda entity; the enclosing method `run()` is written here), and what represents the lambda itself and its parameters. Missing from: [Method](../entities/Method.md), [Parameter](../entities/Parameter.md).
- **G40**: Whether the declaration `Runnable r = ...` of a local variable with an initializer is a write Access from the method to the variable (as for a field initializer, see the Initializer gap). Missing from: [Access](../entities/Access.md), [LocalVariable](../entities/LocalVariable.md).
- **G41**: Whether the candidates of `r.run()` list overriding methods found in the analysed code (`Anon.run()`) beside the stub `Runnable.run()` (`r` is a lambda here, so the anonymous class is not even the runtime target). Missing from: [Invocation](../entities/Invocation.md).
- **G42**: What `new Runnable() { ... }` invokes: the constructor of the anonymous class (it has none declared), or a stub constructor of the interface `Runnable`; no candidate written. Missing from: [Class](../entities/Class.md), [Invocation](../entities/Invocation.md).
- **G43**: Whether an anonymous class `new I() { }` has an Implementation to `I` (or an Inheritance to `C` for `new C() { }`); it is written here as an Implementation. Missing from: [Class](../entities/Class.md), [Implementation](../entities/Implementation.md).
