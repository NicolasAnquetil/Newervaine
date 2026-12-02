# TParametricEntity

## Purpose

Abstract: represents a type with parameters. It can be a parametric class, a
parametric method or a parametric interface.

## In Java

The declaration of a generic class (JLS 8.1.2), a generic interface
(JLS 9.1.2) or a generic method or constructor (JLS 8.4.4, 8.8.4).

```java
class Box<T> { }                  // ParametricClass Box
interface Source<S> { }           // ParametricInterface Source
<T> void m(T t) { }               // ParametricMethod m
```

What the metamodel offers:

- Famix: since parameterized (that is, concrete) entities are not represented
  anymore, a parametric entity is always generic and has at least one type
  parameter. Its `isConcreteEntity`, `genericEntity` and `usesGenerics` methods
  are deprecated for that reason.
- The type parameters are [TypeParameter](../entities/TypeParameter.md)
  entities, reached by `typeParameters`; the type arguments given where the
  generic entity is used are tied to them by
  [Concretization](../entities/Concretization.md) associations
  (see [TParametricAssociation](TParametricAssociation.md)).
- Raw types (JLS 4.8): the metamodel has no entity or property for them.

## Used by

[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md),
[ParametricMethod](../entities/ParametricMethod.md) (directly).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| typeParameters | [TTypeParameter](TTypeParameter.md) | many | genericEntity | yes | | The type parameters of this parametric entity. They can be any type with the exception of primitive types. |

## Open questions

None.
