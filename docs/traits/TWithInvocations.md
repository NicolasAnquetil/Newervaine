# TWithInvocations

## Purpose

Abstract: a behavioural entity that sends invocations.

## In Java

The method invocations (JLS 15.12) and class instance creations (JLS 15.9)
made in the body of a method:

```java
void n() { m(); }   // n sends one invocation, whose candidates include m
```

## Used by

Via [TWithStatements](TWithStatements.md) and [TMethod](TMethod.md):
[Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| outgoingInvocations | TInvocation | many | sender | yes | | Outgoing invocations sent by this behaviour. |
| numberOfOutgoingInvocations | Number | one | | yes | | The number of invocations in a method. |

See [Invocation](../entities/Invocation.md) and [TInvocation](TInvocation.md).

## Open questions

None.
