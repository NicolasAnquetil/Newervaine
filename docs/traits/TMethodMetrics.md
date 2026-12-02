# TMethodMetrics

## Purpose

Abstract: metrics of a method. Famix gives no trait comment.

## In Java

A method, constructor or initializer (JLS 8.4, 8.8, 8.6, 8.7). The
cyclomatic complexity counts the linear-independent paths through its body;
see [metrics](../metrics.md) for the definitions.

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md) and
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| hierarchyNestingLevel | Number | one | | yes | | The nesting level in the hierarchy. |
| numberOfAnnotationInstances | Number | one | | yes | | No Famix comment. |
| cyclomaticComplexity | Number | one | | | | The number of linear-independent paths through a method. |

`cyclomaticComplexity` is not derived: it is a stored metric (see
[metrics](../metrics.md)). `numberOfAnnotationInstances` is also declared by
[TWithAnnotationInstances](TWithAnnotationInstances.md) (see
[metamodel.md](../metamodel.md), inconsistencies); the definition that Famix
gives is the one of that trait. `hierarchyNestingLevel` is also declared by
[TWithInheritances](TWithInheritances.md) and [TAttribute](TAttribute.md).

## Open questions

None.
