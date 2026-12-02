# TImplementable

## Purpose

Abstract: an entity that can be the target of an implementation, for example
an interface.

## In Java

The interface named in the `implements` clause of a class (JLS 8.1.5):

```java
class A implements I { }   // I is the implementable, A the implementing class
```

## Used by

Directly: [Interface](../entities/Interface.md), [AnnotationType](../entities/AnnotationType.md);
[ParametricInterface](../entities/ParametricInterface.md) via [Interface](../entities/Interface.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| implementations | TImplementation | many | interface | yes | | Implementation relationships. |

See [Implementation](../entities/Implementation.md).

## Open questions

None.
