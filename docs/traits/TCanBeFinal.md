# TCanBeFinal

## Purpose

Entity can be declared final.

## In Java

The `final` modifier (JLS 4.12.4, 8.1.1.2, 8.3.1.2, 8.4.3.3).

```java
final class A {                 // Class isFinal
    final int f = 1;             // Attribute isFinal
    final void m(final int p) {  // Method, Parameter isFinal
        final int l = 2;         // LocalVariable isFinal
    }
}
```

## Used by

Directly: [Attribute](../entities/Attribute.md), [Class](../entities/Class.md), [Interface](../entities/Interface.md), [LocalVariable](../entities/LocalVariable.md), [Method](../entities/Method.md), [Parameter](../entities/Parameter.md). Via a super-trait: [Exception](../entities/Exception.md), [Initializer](../entities/Initializer.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isFinal | Boolean | one | | | | Entity can be declared final (default false). |

## Open questions

None.
