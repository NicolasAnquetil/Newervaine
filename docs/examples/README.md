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
- **GAP-n**: the docs say nothing needed to write the row. The entry n of the section Gaps found
  of the same example says what is missing and from which page. Where a row nevertheless shows a
  value next to a GAP marker, the value is a provisional choice so that the model stays readable;
  it is not a fact of the docs.

## Conventions used by every example

These are choices, not facts: each is a gap of the docs and is listed in the Gaps found section of
every example.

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
  `cyclomaticComplexity`) are not written: [metrics](../metrics.md) leaves what they count open.
