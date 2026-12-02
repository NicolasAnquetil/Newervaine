# TAttribute

## Purpose

A field of a class. It is an attribute of its parent type.

## In Java

A field (JLS 8.3), see [Attribute](../entities/Attribute.md).

```java
class A { private int count; }   // count is an attribute of A
```

## Used by

[Attribute](../entities/Attribute.md) (directly), and
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) through
[TAnnotationTypeAttribute](TAnnotationTypeAttribute.md).

## Properties

Extends [TStructuralEntity](TStructuralEntity.md), which gives it `name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| hierarchyNestingLevel | Number | one | | yes | | Attribute hierarchy nesting level; computed from the nesting level of the parent type. |
| parentType | [TWithAttributes](TWithAttributes.md) | one | attributes | | yes | Type declaring the attribute. |

## Open questions

None.
