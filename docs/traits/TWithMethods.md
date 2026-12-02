# TWithMethods

## Purpose

Abstract: an entity that declares methods.

## In Java

The methods (and constructors) declared in the body of a class, interface,
enum or annotation type (JLS 8.4, 8.8, 9.4).

## Used by

Directly: [Type](../entities/Type.md), hence [Class](../entities/Class.md),
[Interface](../entities/Interface.md), [Enum](../entities/Enum.md),
[Exception](../entities/Exception.md),
[PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md),
[ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md);
[Interface](../entities/Interface.md) and [Enum](../entities/Enum.md) also
implement it directly. Extended by [TClass](TClass.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| methods | TMethod | many | parentType | yes | | Methods declared by this type. |
| numberOfMethods | Number | one | | yes | | The number of methods in a class. |
| numberOfAbstractMethods | Number | one | | yes | | The number of abstract methods in the class. |
| tightClassCohesion | Number | one | | yes | | Tight class cohesion of a class. |
| weightedMethodCount | Number | one | | yes | | The sum of the complexity in a class. |

## Open questions

None.
