# TImplementation

## Purpose

An implementation association between a class and an interface.

## In Java

The `implements` clause of a class (JLS 8.1.5). See
[Implementation](../entities/Implementation.md) for the example.

## Used by

- [Implementation](../entities/Implementation.md) (directly), and its
  subclass `ParametricImplementation` (page pending).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| interface | TImplementable | one | implementations | | | Interface linked to in this relationship. To-side of the association. |
| implementingClass | TCanImplement | one | interfaceImplementations | | | Class linked to in this relationship. From-side of the association. |

## Open questions

None.
