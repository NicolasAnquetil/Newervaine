# ParametricReference

## Purpose

A Java reference association that is linked to concretizations: an
[Reference](Reference.md) that is also a
[TParametricAssociation](../traits/TParametricAssociation.md) (Famix: an
association that is linked to a parameter concretization).

## In Java

A reference to an entity manipulated as a variable (see [Reference](Reference.md)) that is linked to concretizations.

```java
class A<T> { static void aStaticMethod() { } }
void a() {
    A.aStaticMethod();   // a Reference from a to the generic class A
}
```

What the metamodel offers:

- `ParametricReference` is an [Reference](Reference.md) (same ends, see its page) that adds the
  property `concretizations` of
  [TParametricAssociation](../traits/TParametricAssociation.md): the
  [Concretization](Concretization.md) associations it triggers
  (`triggeringAssociation` is the opposite).
- Famix: a [Concretization](Concretization.md) is always triggered by another
  association whose target is a parametric entity
  ([TParametricEntity](../traits/TParametricEntity.md)); the type parameter of
  that entity is the target of the concretization, the type argument its
  source.
- The `referredEntity` of a `Reference` is a [TReferenceable](../traits/TReferenceable.md); [ParametricClass](ParametricClass.md) and [ParametricInterface](ParametricInterface.md) are types, hence referenceable.
- The metamodel has no other property on `ParametricReference` for the type arguments:
  they are reached through `concretizations` and, on each
  [Concretization](Concretization.md), `typeArgument`.

## Hierarchy

- Superclass: [Reference](Reference.md).
- Traits: [TParametricAssociation](../traits/TParametricAssociation.md).
- Subclasses: none.

## Properties

Properties `ParametricReference` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricAssociation](../traits/TParametricAssociation.md):
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `triggeringAssociation`, derived: the parameter concretizations
associated with this association).

From [TReference](../traits/TReference.md): `referencer` (one
[TWithReferences](../traits/TWithReferences.md), opposite
`outgoingReferences`: the source entity making the reference),
`referredEntity` (one [TReferenceable](../traits/TReferenceable.md), opposite
`incomingReferences`: the target entity referenced).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
