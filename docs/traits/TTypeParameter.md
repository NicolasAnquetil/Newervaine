# TTypeParameter

## Purpose

Abstract: the generic type parameter associated to a parametric entity.
Entities using this trait should also use [TType](TType.md).

## In Java

A type variable (JLS 4.4) declared by the type parameter section of a generic
class (JLS 8.1.2), interface (JLS 9.1.2), method (JLS 8.4.4) or constructor
(JLS 8.8.4); see [TypeParameter](../entities/TypeParameter.md).

```java
class Box<T> { }      // T: declared by the parametric entity Box (genericEntity)
```

## Used by

[TypeParameter](../entities/TypeParameter.md) (directly).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| genericEntity | [TParametricEntity](TParametricEntity.md) | one | typeParameters | | | Generic entity that declares this type parameter. |
| concretizations | [TConcretization](TConcretization.md) | many | typeParameter | yes | | Known concretizations of this type parameter. |

## Open questions

None.
