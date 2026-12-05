# Worked examples

Five small Java programs, each with the FamixJava model expected for it. They
are written from the pages of `docs/` alone, with the decisions taken on
[#18](https://github.com/NicolasAnquetil/Newervaine/issues/18): whatever the pages do not settle
is marked, never guessed. They are meant to become the first acceptance tests
of the parser (phase 2).

| Example | Exercises |
|---|---|
| [01-basic-class](01-basic-class.md) | package, class, fields, field initializer, constructor, methods, parameter, `this`, accesses, one invocation, stubs, primitive type |
| [02-inheritance-interfaces](02-inheritance-interfaces.md) | interfaces, `extends`, `implements`, abstract class and method, `super`, static call (Invocation and Reference), stubs in nested packages |
| [03-generics](03-generics.md) | generic class and method, bounded type parameter, import, `IntBox extends Box<Integer>` (ParametricInheritance, Concretization), `List<T>` (unsettled) |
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
   with `encoding` (always `UTF-8` here), `fileName`, `startPos`, `endPos`. Associations are anchored too,
   except the implicit Inheritance to `Object` / `Enum`.
5. Totals line, then the section Unsettled.

Id prefixes (only a naming aid): `P` Package, `T` type (class, interface, enum, primitive,
annotation type, type parameter), `M` method (also Initializer), `V` variable (attribute, parameter,
local variable, implicit variable, annotation type attribute), `N` annotation instance and its
attributes, `E` EntityTyping, `C` Concretization, `X` Access, `I` Invocation, `H` Inheritance, `L` Implementation,
`R` Reference, `G` Import, `S` source anchor. A property equal to its default (false, nil, empty)
is not written; derived properties (`isConstructor`, `isInnerClass`, opposites, ...) are not written.

Positions: byte offsets in the file as written in the code block, `startPos` counting from 1 and
`endPos` the last byte of the element (inclusive), computed by a script on the exact bytes.
All programs are ASCII, so bytes equal characters.

## Markers

**UNSETTLED: see <page> open question**: the page lists an open question about the metamodel. The
value is left out.

## Decisions of #18

The gaps the first version of these examples found (anchor ranges, stubs, `this`/`super`, implicit
inheritance, signatures, `<Initializer>`, anonymous and local classes, ...) were decided on
[#18](https://github.com/NicolasAnquetil/Newervaine/issues/18). Each decision is now stated on the entity
or trait page it concerns (the added lines say "decision on #18"), and the examples apply them.
Stored metrics follow [metrics](../metrics.md): `numberOfLinesOfCode` counts the lines of the anchor,
`cyclomaticComplexity` is the branches plus 1 (a `catch` counts as a branch), `numberOfStatements`
counts the Java statements of the body (nested ones included), `numberOfConditionals` is not used.
The order of associations (`previous` / `next`) is not written.

## Still open

- Uses of parameterized types the modularmoose.org post does not cover: generic method calls, a
  static call on a generic class, a type parameter as type argument (example 03, `List<T> items`),
  wildcards, nested arguments, raw types. See the open question of
  [Concretization](../entities/Concretization.md).
- The format of `value` for an array, an enum constant or a class literal. See the open question of
  [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md). No example holds one yet.
