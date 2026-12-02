# TInheritance

## Purpose

An inheritance association between two types: a subclass and its superclass.

## In Java

The `extends` clause of a class (JLS 8.1.4) and of an interface (JLS 9.1.3).
See [Inheritance](../entities/Inheritance.md) for the example and for the
implicit `extends Object`.

## Used by

- [Inheritance](../entities/Inheritance.md) (directly), and its subclass
  `ParametricInheritance` (page pending).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| superclass | TWithInheritances | one | subInheritances | | | Superclass linked to in this relationship. To-side of the association. |
| subclass | TWithInheritances | one | superInheritances | | | Subclass linked to in this relationship. From-side of the association. |

## Open questions

None.
