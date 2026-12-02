# EnumValue

## Purpose

A value defined in an enum. These are attributes of enums with default values.

## In Java

An enum constant (JLS 8.9.1).

```java
public enum Day {
    SUNDAY, MONDAY, TUESDAY, WEDNESDAY,
    THURSDAY, FRIDAY, SATURDAY            // seven EnumValues
}
```

What the metamodel offers:

- An `EnumValue` has a `name`, a `typing`, `comments` and
  `annotationInstances`; its container is `parentEnum`, a
  [TWithEnumValues](../traits/TWithEnumValues.md) ([Enum](Enum.md)).
- `EnumValue` is not an [Attribute](Attribute.md), although Famix calls enum
  values attributes of enums: it is a sibling `Variable`, and
  [Enum](Enum.md) holds it in `enumValues`, not in `attributes`.
- The moose name of an enum value is the moose name of its enum, `::`, then
  its name (`mooseNameOn:` of `FamixTEnumValue`).
- No property records the arguments of the constant or its class body
  (JLS 8.9.1), and the modifiers `isFinal`, `isClassSide` and `visibility` are
  not available on an `EnumValue`.

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TEnumValue](../traits/TEnumValue.md), [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `EnumValue` declares itself, from no trait (10):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

## Inherited properties

From [TEnumValue](../traits/TEnumValue.md): `parentEnum` (one `TWithEnumValues`, container, opposite `enumValues`: the enum declaring the value).

From [TStructuralEntity](../traits/TStructuralEntity.md), through its super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`, opposite `candidates`), and derived `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [TWithComments](../traits/TWithComments.md): `comments` (many `TComment`, opposite `commentedEntity`, derived), `hasComments`, `numberOfComments`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from [TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
