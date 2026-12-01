# TWithLocalVariables

## Purpose

Abstract: a behavioural entity that defines local variables.

## In Java

The local variables declared in the body of a method or constructor
(JLS 14.4):

```java
int sum(int[] xs) {
    int total = 0;          // local variable
    for (int x : xs) {      // x is a local variable too
        total += x;
    }
    return total;
}
```

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| localVariables | TLocalVariable | many | parentBehaviouralEntity | yes | | Variables locally defined by this behaviour. |

`LocalVariable` has no page yet.

## Open questions

None.
