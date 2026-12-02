# ParametricEntityTyping

## Purpose

A Java entity typing association that is linked to concretizations: an
[EntityTyping](EntityTyping.md) that is also a
[TParametricAssociation](../traits/TParametricAssociation.md) (Famix: an
association that is linked to a parameter concretization).

## In Java

The declared type of a variable or of a method when that type is a parameterized type (JLS 4.5), such as `List<String>`.

```java
class A {
    List<String> f;                // EntityTyping: Attribute f -> List; String is a type argument
    Map<String, Integer> m() { return null; }  // Method m -> Map; two type arguments
}
```

What the metamodel offers:

- `ParametricEntityTyping` is an [EntityTyping](EntityTyping.md) (same ends, see its page) that adds the
  property `concretizations` of
  [TParametricAssociation](../traits/TParametricAssociation.md): the
  [Concretization](Concretization.md) associations it triggers
  (`triggeringAssociation` is the opposite).
- Famix: a [Concretization](Concretization.md) is always triggered by another
  association whose target is a parametric entity
  ([TParametricEntity](../traits/TParametricEntity.md)); the type parameter of
  that entity is the target of the concretization, the type argument its
  source.
- The target of an `EntityTyping`, the `declaredType`, is a [TType](../traits/TType.md); [ParametricClass](ParametricClass.md) and [ParametricInterface](ParametricInterface.md) are types.
- The metamodel has no other property on `ParametricEntityTyping` for the type arguments:
  they are reached through `concretizations` and, on each
  [Concretization](Concretization.md), `typeArgument`.

## Hierarchy

- Superclass: [EntityTyping](EntityTyping.md).
- Traits: [TParametricAssociation](../traits/TParametricAssociation.md).
- Subclasses: none.

## Properties

Properties `ParametricEntityTyping` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricAssociation](../traits/TParametricAssociation.md):
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `triggeringAssociation`, derived: the parameter concretizations
associated with this association).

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
