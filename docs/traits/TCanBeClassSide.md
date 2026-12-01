# TCanBeClassSide

## Purpose

Entity can be declared class side, i.e. static.

## In Java

The `static` modifier (JLS 8.3.1.1, 8.4.3.2, 8.5.1; class side = static).

```java
class A {
    static int count;        // Attribute isClassSide
    static void m() { }      // Method isClassSide
    static class N { }       // nested Class isClassSide
}
```

## Used by

Directly: [Attribute](../entities/Attribute.md), [Class](../entities/Class.md), [Interface](../entities/Interface.md), [Method](../entities/Method.md). Via a super-trait: [Exception](../entities/Exception.md), [Initializer](../entities/Initializer.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isClassSide | Boolean | one | | | | Entity can be declared class side, i.e. static (default false). |

## Open questions

None.
