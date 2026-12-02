# TEntityTyping

## Purpose

An association between an entity and its declared type.

## In Java

The type written in the declaration of a variable (JLS 8.3, 8.4.1, 14.4) or as
the return type of a method (JLS 8.4.5). See
[EntityTyping](../entities/EntityTyping.md) for the example.

## Used by

- [EntityTyping](../entities/EntityTyping.md) (directly), and its subclass
  `ParametricEntityTyping` (page pending).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| declaredType | TType | one | incomingTypings | | | Type of the entity. To-side of the association. |
| typedEntity | TTypedEntity | one | typing | yes | | Entity declaring the type. From-side of the association. |

## Open questions

None.
