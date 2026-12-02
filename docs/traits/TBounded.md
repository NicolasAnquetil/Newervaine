# TBounded

## Purpose

Abstract: represents a bounded wildcard, lower bounded with the keyword
`super` or upper bounded with the keyword `extends`. A Java trait, declared in
the FamixJava entities rather than in the shared traits.

## In Java

A wildcard (JLS 4.5.1) with a bound, or a type variable (JLS 4.4) with a
bound; see [Wildcard](../entities/Wildcard.md) and
[TypeParameter](../entities/TypeParameter.md).

```java
List<? extends Number> a;     // upperBound Number
List<? super Integer> b;      // lowerBound Integer
<T extends Number> void m(T t) { }   // upperBound Number
```

Each bound is one [TBound](TBound.md): a single type. The metamodel has no
property for the additional bounds of an intersection `T extends A & B`
(JLS 4.4).

## Used by

[TypeParameter](../entities/TypeParameter.md),
[Wildcard](../entities/Wildcard.md) (directly).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| upperBound | [TBound](TBound.md) | one | upperBoundedWildcards | | | Upper bound on wildcard, specified by extends keyword. |
| lowerBound | [TBound](TBound.md) | one | lowerBoundedWildcards | | | Lower bound on wildcard, specified by super keyword. |

## Open questions

None.
