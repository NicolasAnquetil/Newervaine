# EntityTyping

## Purpose

An association between an entity and its declared type: the typed entity
declares the type, the declared type is the type of the entity.

## In Java

The declared type of a variable or of a method.

```java
class A {
    int f;                       // EntityTyping: Attribute f -> int
    String m(List<String> p) {   // Method m -> String, Parameter p -> List
        Object o = null;         // LocalVariable o -> Object
        return null;
    }
}
```

What the metamodel offers:

- Famix defines the source of the association as the `typedEntity`
  ([TTypedEntity](../traits/TTypedEntity.md)) and its target as the
  `declaredType` ([TType](../traits/TType.md)).
- Typed entities are the structural entities: [Attribute](Attribute.md)
  (JLS 8.3), [Parameter](Parameter.md) (JLS 8.4.1),
  [LocalVariable](LocalVariable.md) (JLS 14.4), [EnumValue](EnumValue.md),
  `AnnotationTypeAttribute`, [ImplicitVariable](ImplicitVariable.md),
  [UnknownVariable](UnknownVariable.md); and [Method](Method.md) with its
  subclasses [Initializer](Initializer.md) and `ParametricMethod`, for the
  return type (JLS 8.4.5).
- `typedEntity` is derived: the association is set from the typed entity,
  through its `typing` (one `EntityTyping`).
- `declaredType` is one [TType](../traits/TType.md): a [Class](Class.md), an
  [Interface](Interface.md), an [Enum](Enum.md),
  [PrimitiveType](PrimitiveType.md)... The metamodel has no property for array
  dimensions.
- A typing whose type is parameterized is a `ParametricEntityTyping`
  (separate entity, page pending).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TEntityTyping](../traits/TEntityTyping.md).
- Subclasses: `ParametricEntityTyping` (page pending).

## Properties

Properties `EntityTyping` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TEntityTyping](../traits/TEntityTyping.md): `declaredType` (one
[TType](../traits/TType.md), opposite `incomingTypings`: the type of the
entity), `typedEntity` (one [TTypedEntity](../traits/TTypedEntity.md),
opposite `typing`, derived: the entity declaring the type).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
