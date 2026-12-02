# TImplicitVariable

## Purpose

A variable defined by the compiler in a context, such as `this` or `super`.

## In Java

`this` (JLS 15.8.3) and `super` (JLS 15.11.2), see
[ImplicitVariable](../entities/ImplicitVariable.md).

```java
class B extends A { int get() { return this.x + super.x; } }
```

## Used by

[ImplicitVariable](../entities/ImplicitVariable.md).

## Properties

Extends [TStructuralEntity](TStructuralEntity.md), which gives it `name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentBehaviouralEntity | [TWithImplicitVariables](TWithImplicitVariables.md) | one | implicitVariables | | yes | The behaviour containing this implicit variable. |

## Open questions

None.
