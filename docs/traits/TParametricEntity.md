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

- Famix deprecates four methods of this trait (`genericEntity`,
  `isConcreteEntity`, `isGenericEntity`, `usesGenerics`) with the message that
  parameterized (that is, concrete) entities are not represented anymore and
  that a parametric entity is always generic; `usesGenerics` adds that it has
  at least one type parameter. The deprecated method `genericEntity` is not
  the property `genericEntity` of [TTypeParameter](TTypeParameter.md).
- The type parameters are [TypeParameter](../entities/TypeParameter.md)
  entities, reached by `typeParameters`. For the concretizations, see
  [TParametricAssociation](TParametricAssociation.md) and
  [Concretization](../entities/Concretization.md).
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
