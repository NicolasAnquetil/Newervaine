# TInheritance

## Purpose

A Java inheritance association.

## In Java

The `extends` clause of a class (JLS 8.1.4) and of an interface (JLS 9.1.3).
See [Inheritance](../entities/Inheritance.md) for the example and for the
implicit `extends Object`.

## Used by

- [Inheritance](../entities/Inheritance.md) (directly), and its subclass
  [ParametricInheritance](../entities/ParametricInheritance.md).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| superclass | TWithInheritances | one | subInheritances | | | Superclass linked to in this relationship. (target) |
| subclass | TWithInheritances | one | superInheritances | | | Subclass linked to in this relationship. (source) |

`(target)` and `(source)` mark the properties flagged `<target>` and `<source>` in Famix.

## Open questions

None.
