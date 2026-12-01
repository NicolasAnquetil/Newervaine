# TWithParameters

## Purpose

Abstract: a behavioural entity that declares formal parameters.

## In Java

The formal parameters of a method or constructor (JLS 8.4.1, 8.8.1):

```java
int addNumbers(int a, int b) { return a + b; }   // two parameters: a and b, both of declared type int
```

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parameters | TParameter | many | parentBehaviouralEntity | yes | | List of formal parameters declared by this behaviour. |
| numberOfParameters | Number | one | | yes | | The number of parameters in a method. |

`Parameter` has no page yet.

## Open questions

None.
