# TBound

## Purpose

Abstract: represents a bound for a lower bounded and upper bounded wildcard.
A Java trait, declared in the FamixJava entities rather than in the shared
traits.

## In Java

The type that follows `extends` or `super` in a bounded wildcard (JLS 4.5.1)
or after `extends` in a type parameter (JLS 4.4).

```java
List<? extends Number> a;     // Number: the upper bound of the wildcard
List<? super Integer> b;      // Integer: the lower bound of the wildcard
<T extends Comparable<T>> void m(T t) { }   // Comparable<T>: the upper bound of T
```

The bounded side is a [TBounded](TBounded.md): `upperBound` and `lowerBound`
there are one-valued, so a bounded entity has one type as upper bound; the
metamodel has no property for the further bounds of `T extends A & B`.

## Used by

[Type](../entities/Type.md) (directly), so every type:
[Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Enum](../entities/Enum.md), [PrimitiveType](../entities/PrimitiveType.md),
[AnnotationType](../entities/AnnotationType.md),
[TypeParameter](../entities/TypeParameter.md),
[Wildcard](../entities/Wildcard.md), and through `Class` and `Interface`
[Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| upperBoundedWildcards | [TBounded](TBounded.md) | many | upperBound | yes | | Wildcards upper bounded by this bound. |
| lowerBoundedWildcards | [TBounded](TBounded.md) | many | lowerBound | yes | | Wildcards lower bounded by this bound. |

## Open questions

None.
