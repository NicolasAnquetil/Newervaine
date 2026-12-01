# TCanBeSynchronized

## Purpose

Allows an entity to be synchronized (FamixJava-specific trait).

## In Java

The `synchronized` modifier (JLS 8.4.3.6; the modifier of a method, not the `synchronized` statement).

```java
public class SynchronizedCounter {
    private int c = 0;
    public synchronized void increment() { c++; }   // Method isSynchronized
}
```

## Used by

Directly: [Method](../entities/Method.md). Via a super-trait: [Initializer](../entities/Initializer.md), [ParametricMethod](../entities/ParametricMethod.md). FamixJava-specific trait (defined in the Famix Java generator).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isSynchronized | Boolean | one | | | | Entity can be declared synchronized (default false). |

## Open questions

None.
