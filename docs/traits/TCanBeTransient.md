# TCanBeTransient

## Purpose

Allows an entity to be transient, i.e. not serialized (FamixJava-specific trait).

## In Java

The `transient` modifier (JLS 8.3.1.3; a field excluded from default serialization).

```java
public class Student implements Serializable {
    transient int age;   // Attribute isTransient: not serialized
}
```

## Used by

Directly: [Attribute](../entities/Attribute.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isTransient | Boolean | one | | | | Entity can be declared transient (default false). |

## Open questions

None.
