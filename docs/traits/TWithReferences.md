# TWithReferences

## Purpose

Abstract: an entity that references other entities.

## In Java

A reference is created whenever an entity is manipulated as a variable, for
example a class passed as a parameter, or a static method invoked on a class:

```java
void m() {
    Util.help();   // reference from m to the class Util
}
```

## Used by

Via [TWithStatements](TWithStatements.md) and [TMethod](TMethod.md):
[Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| outgoingReferences | TReference | many | referencer | yes | | References from this entity to other entities. |

See [Reference](../entities/Reference.md) and [TReference](TReference.md).

## Open questions

None.
