# TImplementation

## Purpose

A Java implementation association.

## In Java

The `implements` clause of a class (JLS 8.1.5). See
[Implementation](../entities/Implementation.md) for the example.

## Used by

- [Implementation](../entities/Implementation.md) (directly), and its
  subclass [ParametricImplementation](../entities/ParametricImplementation.md).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| interface | TImplementable | one | implementations | | | Interface linked to in this relationship. (target) |
| implementingClass | TCanImplement | one | interfaceImplementations | | | Class linked to in this relationship. (source) |

`(target)` and `(source)` mark the properties flagged `<target>` and `<source>` in Famix.

## Open questions

None.
