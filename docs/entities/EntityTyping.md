# EntityTyping

## Purpose

A Java entity typing association.

## In Java

The declared type of a variable or of a method.

```java
class A {
    int f;                       // EntityTyping: Attribute f -> int
    String m(Object p) {         // Method m -> String, Parameter p -> Object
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
  [AnnotationTypeAttribute](AnnotationTypeAttribute.md), [ImplicitVariable](ImplicitVariable.md),
  [UnknownVariable](UnknownVariable.md); and [Method](Method.md) with its
  subclasses [Initializer](Initializer.md) and [ParametricMethod](ParametricMethod.md), for the
  return type (JLS 8.4.5).
- `typedEntity` is derived: it is the opposite of `typing` of
  [TTypedEntity](../traits/TTypedEntity.md).
- `declaredType` is one [TType](../traits/TType.md): a [Class](Class.md), an
  [Interface](Interface.md), an [Enum](Enum.md),
  [PrimitiveType](PrimitiveType.md)... The metamodel has no property for array
  dimensions.
- [ParametricEntityTyping](ParametricEntityTyping.md) is a subclass that adds [TParametricAssociation](../traits/TParametricAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TEntityTyping](../traits/TEntityTyping.md).
- Subclasses: [ParametricEntityTyping](ParametricEntityTyping.md).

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
