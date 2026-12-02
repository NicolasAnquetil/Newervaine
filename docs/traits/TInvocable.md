# TInvocable

## Purpose

Abstract: an entity that can be invoked, that is, the target of invocations.

## In Java

A method or constructor that a method invocation expression (JLS 15.12) or a
class instance creation expression (JLS 15.9) can designate:

```java
class A {
    void m() { }
    void n() { m(); }   // an invocation whose candidates include A.m
}
```

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| incomingInvocations | TInvocation | many | candidates | yes | | Incoming invocations from other behaviours: the invocations that list this entity among their candidates. |

See [Invocation](../entities/Invocation.md) and [TInvocation](TInvocation.md).

## Open questions

None.
