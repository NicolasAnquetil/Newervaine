# TWithAttributes

## Purpose

Abstract: an entity that declares attributes.

## In Java

The fields declared in the body of a class, interface, enum or annotation
type (JLS 8.3, 9.3).

## Used by

Directly: [Interface](../entities/Interface.md), [Enum](../entities/Enum.md),
[AnnotationType](../entities/AnnotationType.md), and (via [TClass](TClass.md)) [Class](../entities/Class.md)
with its subclasses [Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md); [ParametricInterface](../entities/ParametricInterface.md) via [Interface](../entities/Interface.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| attributes | [TAttribute](TAttribute.md) | many | parentType | yes | | List of attributes declared by this type. |
| numberOfAttributes | Number | one | | yes | | The number of attributes in the class. |

## Open questions

None.
