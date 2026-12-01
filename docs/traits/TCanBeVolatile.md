# TCanBeVolatile

## Purpose

Allows an entity to be volatile (FamixJava-specific trait).

## In Java

The `volatile` modifier (JLS 8.3.1.4; a field whose reads and writes are consistently visible across threads).

```java
public class SharedObject {
    public volatile int counter = 0;   // Attribute isVolatile
}
```

## Used by

Directly: [Attribute](../entities/Attribute.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isVolatile | Boolean | one | | | | Entity can be declared volatile (default false). |

## Open questions

None.
