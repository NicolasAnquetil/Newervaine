# Attribute

## Purpose

A field of a class. It is an attribute of its parent type (`parentType`).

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
}
interface I { int MAX = 10; }          // implicitly public static final (JLS 9.3)
enum E { ONE; int weight; }            // weight is an Attribute of E
```

What the metamodel offers:

- Modifiers: `isClassSide` (`static`), `isFinal`, `isTransient`,
  `isVolatile` and `visibility` (see [THasVisibility](../traits/THasVisibility.md)).
- The declared type: `typing`, an association to a type.
- The declaring type: `parentType`, any [TWithAttributes](../traits/TWithAttributes.md)
  (class, interface, enum, annotation type, and their parametric variants).
- Annotations on the field: `annotationInstances`.
- Initializer expression: the metamodel has no property for it; the
  [Initializer](Initializer.md) entity stands for the field initializers of
  a class.

Not an `Attribute`: enum constants ([EnumValue](EnumValue.md)), annotation
type elements `int value();` ([AnnotationTypeAttribute](AnnotationTypeAttribute.md)),
local variables ([LocalVariable](LocalVariable.md)), parameters
([Parameter](Parameter.md)), `this` / `super`
([ImplicitVariable](ImplicitVariable.md)).

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TAttribute](../traits/TAttribute.md), [TCanBeClassSide](../traits/TCanBeClassSide.md), [TCanBeFinal](../traits/TCanBeFinal.md), [TCanBeTransient](../traits/TCanBeTransient.md), [TCanBeVolatile](../traits/TCanBeVolatile.md), [THasVisibility](../traits/THasVisibility.md), [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `Attribute` declares itself, from no trait (10):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | True if the attribute is only accessed by its accessor methods (getters and setters) and those accessors are dead. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

## Inherited properties

From [TAttribute](../traits/TAttribute.md): `parentType` (one `TWithAttributes`, container, opposite `attributes`: the declaring type), `hierarchyNestingLevel` (derived).

From [TStructuralEntity](../traits/TStructuralEntity.md), through its super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`, opposite `candidates`), and derived `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From the other direct traits:

- [TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide`.
- [TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`.
- [TCanBeTransient](../traits/TCanBeTransient.md): `isTransient`.
- [TCanBeVolatile](../traits/TCanBeVolatile.md): `isVolatile`.
- [THasVisibility](../traits/THasVisibility.md): `visibility`, and derived `isPublic`, `isProtected`, `isPrivate`, `isPackageVisibility`.
- [TWithComments](../traits/TWithComments.md): `comments` (many `TComment`, opposite `commentedEntity`, derived), `hasComments`, `numberOfComments`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from [TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
