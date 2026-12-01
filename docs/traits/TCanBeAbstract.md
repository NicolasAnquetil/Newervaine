# TCanBeAbstract

## Purpose

Entity can be declared abstract.

## In Java

The `abstract` modifier (JLS 8.1.1.1, 8.4.3.1).

```java
abstract class A {           // Class A isAbstract
    abstract void m();       // Method isAbstract
}
```

## Used by

Directly: [Class](../entities/Class.md), [Method](../entities/Method.md). Via a super-trait: [Exception](../entities/Exception.md), [Initializer](../entities/Initializer.md), [ParametricClass](../entities/ParametricClass.md), [ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isAbstract | Boolean | one | | | | Entity can be declared abstract (default false). |

## Open questions

None.
