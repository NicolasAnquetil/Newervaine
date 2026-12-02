# Concretization

## Purpose

The relation between a concrete type and a generic type parameter. It is
always triggered by another association, whose target is a parametric entity
whose generic parameter is the target of this concretization.

## In Java

The binding of a type argument (JLS 4.5.1) to the type parameter (JLS 4.4) it
instantiates.

```java
class A<T> { }          // A: a ParametricClass; T: its TypeParameter
class B extends A<String> { }
// Concretization: typeArgument String -> typeParameter T,
// triggered by the association whose target is A (here the inheritance of B)
```

What the metamodel offers:

- Famix defines the source of the association as the `typeArgument`
  ([TTypeArgument](../traits/TTypeArgument.md)): the type argument that
  concretizes the type parameter; and its target as the `typeParameter`
  ([TTypeParameter](../traits/TTypeParameter.md)): the type parameter linked
  to in this relationship.
- `triggeringAssociation` is a
  [TParametricAssociation](../traits/TParametricAssociation.md): one of
  [ParametricInheritance](ParametricInheritance.md),
  [ParametricImplementation](ParametricImplementation.md),
  [ParametricEntityTyping](ParametricEntityTyping.md),
  [ParametricInvocation](ParametricInvocation.md),
  [ParametricReference](ParametricReference.md); `concretizations` is the
  opposite.
- Type arguments are the types that implement `TTypeArgument`: [Class](Class.md),
  [Interface](Interface.md), [Enum](Enum.md),
  [AnnotationType](AnnotationType.md), [PrimitiveType](PrimitiveType.md),
  [TypeParameter](TypeParameter.md) and [Wildcard](Wildcard.md), so
  `List<? extends Number>` and `List<T>` have a type argument too. Their
  `outgoingConcretizations` is the opposite of `typeArgument`.
- Type parameters are the [TypeParameter](TypeParameter.md) entities;
  their `concretizations` (Famix: known concretizations of this type
  parameter) is the opposite of `typeParameter`.
- Famix: a parametric entity is always generic; parameterized (concrete)
  entities are not represented. The concretizations are what the metamodel
  offers to relate a use of a parameterized type to the generic entity.
- Order of several concretizations: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TConcretization](../traits/TConcretization.md).
- Subclasses: none.

## Properties

Properties `Concretization` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TConcretization](../traits/TConcretization.md): `typeArgument` (one
[TTypeArgument](../traits/TTypeArgument.md), opposite
`outgoingConcretizations`: the type argument), `typeParameter` (one
[TTypeParameter](../traits/TTypeParameter.md), opposite `concretizations`: the
type parameter), `triggeringAssociation` (one
[TParametricAssociation](../traits/TParametricAssociation.md), opposite
`concretizations`: the association that triggers this concretization).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
