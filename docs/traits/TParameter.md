# TParameter

## Purpose

One parameter in a behavioural declaration (method, lambda...).

## In Java

A formal parameter (JLS 8.4.1), see [Parameter](../entities/Parameter.md).

```java
int addNumbers(int a, int b) { return a + b; }   // two parameters: a and b, both of declared type int
```

## Used by

[Parameter](../entities/Parameter.md).

## Properties

Extends [TStructuralEntity](TStructuralEntity.md), which gives it `name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentBehaviouralEntity | [TWithParameters](TWithParameters.md) | one | parameters | | yes | Behavioural entity containing this parameter. |

## Open questions

None.
