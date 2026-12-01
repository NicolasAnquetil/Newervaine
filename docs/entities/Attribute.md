# Attribute

## Purpose

A field of a class-like type: a variable declared directly in the body of a
class, interface, enum or annotation type, owned by that type
(`parentType`). It has a name, a declared type (`typing`), modifiers
(`static`, `final`, `transient`, `volatile`, visibility), comments, and is the
target of `Access` associations from methods. Famix class comment: none on
`FamixJavaAttribute`; the meaning comes from `FamixTAttribute` ("a field of a
class").

## In Java

A field (JLS 8.3): a variable declared directly in the body of a class,
interface, enum or annotation type, one `Attribute` per declarator.

```java
class A {
    private int count;                 // visibility 'private', typing int
    static final String NAME = "a";    // isClassSide, isFinal
    transient Object cache;            // isTransient
    volatile boolean ready;            // isVolatile
    int a, b;                          // two Attributes, a and b
    int[] x, y[];                      // x : int[], y : int[][]
}
interface I { int MAX = 10; }          // implicitly public static final (JLS 9.3)
enum E { ONE; int weight; }            // weight is an Attribute of E
@interface Ann { int LIMIT = 3; }      // constant of an annotation type (JLS 9.6)
```

Fields of anonymous and local classes belong to that class; fields of a
generic class belong to the `ParametricClass` / `ParametricInterface`.

Not an `Attribute`: enum constants (`EnumValue`), annotation type elements
`int value();` (`AnnotationTypeAttribute`), element values in `@A(x = 1)`
(`AnnotationInstanceAttribute`), local variables (`LocalVariable`), parameters
(`Parameter`), `this` / `super` (`ImplicitVariable`).

## Hierarchy

- Superclass: `Variable` (a `NamedEntity`, a `SourcedEntity`).
- Direct traits: [TAttribute](../traits/TAttribute.md),
  [TCanBeClassSide](../traits/TCanBeClassSide.md),
  [TCanBeFinal](../traits/TCanBeFinal.md),
  [TCanBeTransient](../traits/TCanBeTransient.md),
  [TCanBeVolatile](../traits/TCanBeVolatile.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TWithComments](../traits/TWithComments.md).
- Subclasses: none.
- Sibling `Variable` entities that are not attributes: `EnumValue`,
  `LocalVariable`, `Parameter`, `ImplicitVariable`, `UnknownVariable`,
  `AnnotationTypeAttribute`.

## Properties

Properties `Attribute` declares itself, with no trait (all metrics, all
derived; a parser does not set them):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | Number of incoming dependencies (metric). |
| fanOut | Number | one | | yes | | Number of outgoing dependencies (metric). |
| isDead | Boolean | one | | yes | | Dead entity; for an attribute (TAttribute): accessed only by its own accessors, and those are never called. |
| isRoot | Boolean | one | | yes | | Root of the containment tree (metric). |
| numberOfContainedEntities | Number | one | | yes | | Metric. |
| numberOfDeadChildren | Number | one | | yes | | Metric. |
| numberOfExternalClients | Number | one | | yes | | Metric. |
| numberOfExternalProviders | Number | one | | yes | | Metric. |
| numberOfInternalClients | Number | one | | yes | | Metric. |
| numberOfInternalProviders | Number | one | | yes | | Metric. |

## Inherited properties

From [TAttribute](../traits/TAttribute.md):
`parentType` (one, container, opposite `attributes`: the declaring type),
`hierarchyNestingLevel` (derived metric).

From [TStructuralEntity](../traits/TStructuralEntity.md) (via
[TTypedEntity](../traits/TTypedEntity.md), [TNamedEntity](../traits/TNamedEntity.md),
[TAccessible](../traits/TAccessible.md), [TCanBeStub](../traits/TCanBeStub.md),
[TSourceEntity](../traits/TSourceEntity.md)):

- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `EntityTyping`, opposite `typedEntity`: the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name` (basic name, not qualified).
- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `Access`, opposite `candidates`); derived: `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite `element`, flagged derived), `numberOfLinesOfCode`, derived `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From the other direct traits:

- [TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide` (declared static).
- [TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`.
- [TCanBeTransient](../traits/TCanBeTransient.md): `isTransient`.
- [TCanBeVolatile](../traits/TCanBeVolatile.md): `isVolatile`.
- [THasVisibility](../traits/THasVisibility.md): `visibility` (String: `'public'`, `'protected'`, `'private'` or `'package'` for package-private); derived `isPublic`, `isProtected`, `isPrivate`, `isPackageVisibility`.
- [TWithComments](../traits/TWithComments.md): `comments` (many `Comment`, opposite `commentedEntity`, derived), derived `hasComments`, `numberOfComments`.

From superclasses, via their traits:

- [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md) (`NamedEntity`): `annotationInstances` (many, opposite `annotatedEntity`, derived), derived `numberOfAnnotationInstances`.
- [TInvocationsReceiver](../traits/TInvocationsReceiver.md) (`Variable`): `receivingInvocations` (many `Invocation`, opposite `receiver`, derived).
- `SourcedEntity` (no trait): `numberOfJavaNullChecks` (derived metric).

## Notes for the parser

- One `Attribute` per declarator, each with its own `sourceAnchor` (created
  by the parser); `int a, b;` repeats modifiers, type base, comments and
  annotations on both.
- Set both sides of relations: `parentType` / `parentType.attributes`,
  `typing` / `EntityTyping.typedEntity`, accesses / `incomingAccesses`.
- Implicit modifiers apply (interface and annotation-type fields are
  `static final`, public). Booleans default to `false`.
- A field used but not declared in the analysed sources gets a stub
  `Attribute`; see the stub rule in the [README](../README.md#notes-for-the-parser).
- Code in a field initialiser belongs to the fake `<Initializer>` method of
  the declaring type (see the README). To settle in phase 2: one
  `<Initializer>` per class, or one per kind (static / instance)? (#8)
- Record components: out of scope, no mapping yet.
- Derived properties (metrics, `hasComments`, `isDead`...) are not set.

## Open questions

None so far.
