# TWithImplicitVariables

## Purpose

Abstract: a behavioural entity that uses implicit variables, that is,
variables defined by the compiler in a context.

## In Java

Implicit variables are variables defined by the compiler in a context. In
Java, `this` (JLS 15.8.3) and `super` are examples.

```java
class B extends A {
    int get() { return this.x + super.x; }   // uses the implicit variables this and super
}
```

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| implicitVariables | TImplicitVariable | many | parentBehaviouralEntity | yes | | Implicit variables used locally by this behaviour. |

`ImplicitVariable` has no page yet.

## Open questions

None.
