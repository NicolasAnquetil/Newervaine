# TMethod

## Purpose

Abstract: a behaviour in an object-oriented language. A method is always
contained in a parent type.

## In Java

A method or constructor declared in the body of a class, interface, enum or
annotation type (JLS 8.4, 8.8, 9.4).

```java
class A {
    A() { }                 // constructor: a Method (JLS 8.8)
    int twice(int x) {      // method: a Method, its parentType is A (JLS 8.4)
        return 2 * x;
    }
}
```

## Used by

Directly: [Method](../entities/Method.md). Via `Method`:
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

Extends: [TNamedEntity](TNamedEntity.md), [THasSignature](THasSignature.md),
[TInvocable](TInvocable.md), [TWithParameters](TWithParameters.md),
[TWithLocalVariables](TWithLocalVariables.md),
[TWithImplicitVariables](TWithImplicitVariables.md),
[TWithStatements](TWithStatements.md), `TEntityMetaLevelDependency`,
`TMethodMetrics`, `TTypedEntity` (pages pending).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentType | [TWithMethods](TWithMethods.md) | one | methods | | yes | Type declaring the method. |

## Open questions

None.
