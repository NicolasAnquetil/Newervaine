# ParametricImplementation

## Purpose

A Java implementation association that is linked to concretizations: an
[Implementation](Implementation.md) that is also a
[TParametricAssociation](../traits/TParametricAssociation.md) (Famix: an
association that is linked to a parameter concretization).

## In Java

The `implements` clause of a class (JLS 8.1.5) whose interface is a parameterized type (JLS 4.5), such as `Comparable<A>`.

```java
class A implements Comparable<A> { }   // Implementation A -> Comparable; A is a type argument for Comparable's type parameter
```

What the metamodel offers:

- `ParametricImplementation` is an [Implementation](Implementation.md) (same ends, see its page) that adds the
  property `concretizations` of
  [TParametricAssociation](../traits/TParametricAssociation.md): the
  [Concretization](Concretization.md) associations it triggers
  (`triggeringAssociation` is the opposite).
- Famix: a [Concretization](Concretization.md) is always triggered by another
  association whose target is a parametric entity
  ([TParametricEntity](../traits/TParametricEntity.md)); the type parameter of
  that entity is the target of the concretization, the type argument its
  source.
- The target of an `Implementation`, the `interface`, is a [TImplementable](../traits/TImplementable.md): an [Interface](Interface.md), so possibly a [ParametricInterface](ParametricInterface.md), or an [AnnotationType](AnnotationType.md).
- The metamodel has no other property on `ParametricImplementation` for the type arguments:
  they are reached through `concretizations` and, on each
  [Concretization](Concretization.md), `typeArgument`.

## Hierarchy

- Superclass: [Implementation](Implementation.md).
- Traits: [TParametricAssociation](../traits/TParametricAssociation.md).
- Subclasses: none.

## Properties

Properties `ParametricImplementation` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricAssociation](../traits/TParametricAssociation.md):
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `triggeringAssociation`, derived: the parameter concretizations
associated with this association).

From [TImplementation](../traits/TImplementation.md): `interface` (one
[TImplementable](../traits/TImplementable.md), opposite `implementations`: the
interface), `implementingClass` (one
[TCanImplement](../traits/TCanImplement.md), opposite
`interfaceImplementations`: the class).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
