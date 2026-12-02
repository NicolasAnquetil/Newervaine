# TCanImplement

## Purpose

Abstract: an entity that can be the source of an implementation, for example a
class implementing an interface.

## In Java

The class that declares an `implements` clause (JLS 8.1.5):

```java
class A implements I { }   // A is the implementing class, I the implementable
```

A Java enum may also have an `implements` clause (JLS 8.9); `Enum` does not use
`TCanImplement`.

## Used by

Directly: [Class](../entities/Class.md) and [Exception](../entities/Exception.md).
Also [ParametricClass](../entities/ParametricClass.md), via [Class](../entities/Class.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| interfaceImplementations | TImplementation | many | implementingClass | yes | | Implementation relationships. |

See [Implementation](../entities/Implementation.md).

## Open questions

None.
