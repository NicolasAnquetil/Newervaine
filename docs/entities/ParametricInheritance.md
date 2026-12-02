# ParametricInheritance

## Purpose

A Java inheritance association that is linked to concretizations: an
[Inheritance](Inheritance.md) that is also a
[TParametricAssociation](../traits/TParametricAssociation.md) (Famix: an
association that is linked to a parameter concretization).

## In Java

The `extends` clause of a class (JLS 8.1.4) or of an interface (JLS 9.1.3) whose superclass or superinterface is a parameterized type (JLS 4.5), such as `A<String>`.

```java
class A<T> { }
class B extends A<String> { }   // Inheritance B -> A (the generic class); String is a type argument for T
```

What the metamodel offers:

- `ParametricInheritance` is an [Inheritance](Inheritance.md) (same ends, see its page) that adds the
  property `concretizations` of
  [TParametricAssociation](../traits/TParametricAssociation.md): the
  [Concretization](Concretization.md) associations it triggers
  (`triggeringAssociation` is the opposite).
- Famix: a [Concretization](Concretization.md) is always triggered by another
  association whose target is a parametric entity
  ([TParametricEntity](../traits/TParametricEntity.md)); the type parameter of
  that entity is the target of the concretization, the type argument its
  source.
- The target of an `Inheritance`, the `superclass`, is a [TWithInheritances](../traits/TWithInheritances.md); the generic entities that can be one are [ParametricClass](ParametricClass.md) and [ParametricInterface](ParametricInterface.md) (subclasses of [Class](Class.md) and [Interface](Interface.md)).
- The metamodel has no other property on `ParametricInheritance` for the type arguments:
  they are reached through `concretizations` and, on each
  [Concretization](Concretization.md), `typeArgument`.

## Hierarchy

- Superclass: [Inheritance](Inheritance.md).
- Traits: [TParametricAssociation](../traits/TParametricAssociation.md).
- Subclasses: none.

## Properties

Properties `ParametricInheritance` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricAssociation](../traits/TParametricAssociation.md):
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `triggeringAssociation`, derived: the parameter concretizations
associated with this association).

From [TInheritance](../traits/TInheritance.md): `subclass` (one
[TWithInheritances](../traits/TWithInheritances.md), opposite
`superInheritances`: the subclass), `superclass` (one `TWithInheritances`,
opposite `subInheritances`: the superclass).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
