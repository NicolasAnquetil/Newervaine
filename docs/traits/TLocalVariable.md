# TLocalVariable

## Purpose

A local variable in the scope of a behavioural entity.

## In Java

A local variable (JLS 14.4), see [LocalVariable](../entities/LocalVariable.md).

```java
void m() { int total = 0; }   // total is a local variable of m
```

## Used by

[LocalVariable](../entities/LocalVariable.md).

## Properties

Extends [TStructuralEntity](TStructuralEntity.md), which gives it `name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentBehaviouralEntity | [TWithLocalVariables](TWithLocalVariables.md) | one | localVariables | | yes | Behavioural entity declaring this local variable. |

## Open questions

None.
