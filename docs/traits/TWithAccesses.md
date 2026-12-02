# TWithAccesses

## Purpose

Abstract: a behavioural entity that accesses variables.

## In Java

The reads and writes of variables (attributes, parameters, local variables)
made in the body of a method:

```java
class A {
    int x;
    void foo() { x = x + 1; }   // foo accesses the attribute x
}
```

## Used by

Via [TWithStatements](TWithStatements.md) and [TMethod](TMethod.md):
[Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| accesses | TAccess | many | accessor | yes | | Accesses to variables made by this behaviour. |

See [Access](../entities/Access.md) and [TAccess](TAccess.md).

## Open questions

None.
