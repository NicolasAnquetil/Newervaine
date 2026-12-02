# TConcretization

## Purpose

The relation between a concrete type and a generic type parameter. This
association is always triggered by another association, whose target is a
parametric entity, whose generic parameter is the target of this
concretization.

## In Java

The binding of a type argument (JLS 4.5.1) to a type parameter (JLS 4.4). See
[Concretization](../entities/Concretization.md) for the example.

Famix defines the source of the association as the `typeArgument` and its
target as the `typeParameter`.

## Used by

[Concretization](../entities/Concretization.md) (directly).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| typeArgument | [TTypeArgument](TTypeArgument.md) | one | outgoingConcretizations | | | The type argument that concretizes the type parameter. (source) |
| typeParameter | [TTypeParameter](TTypeParameter.md) | one | concretizations | | | Type parameter linked to in this relationship. (target) |
| triggeringAssociation | [TParametricAssociation](TParametricAssociation.md) | one | concretizations | | | The association that triggers this concretization. |

`(target)` and `(source)` mark the properties flagged `<target>` and `<source>` in Famix.

## Open questions

None.
