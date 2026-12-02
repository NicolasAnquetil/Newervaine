# TTypedEntity

## Purpose

Abstract: an entity that has a declared type. It holds the association linking
the entity to its declared type.

## In Java

An entity written with a type: a field (JLS 8.3), a formal parameter
(JLS 8.4.1), a local variable (JLS 14.4), and a method, whose return type is
declared (JLS 8.4.5). See [EntityTyping](../entities/EntityTyping.md) for the
example.

Famix adds the method `declaredType`, which answers the declared type of the
`typing` (nil when there is no typing); it is not a property of the metamodel.
`hasDeclaredType` is true when `declaredType` is not nil.

## Used by

Through [TStructuralEntity](TStructuralEntity.md): [Attribute](../entities/Attribute.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md), [EnumValue](../entities/EnumValue.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[LocalVariable](../entities/LocalVariable.md),
[Parameter](../entities/Parameter.md),
[UnknownVariable](../entities/UnknownVariable.md). Through
[TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md), [ParametricMethod](../entities/ParametricMethod.md). No entity
implements it directly.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| typing | TEntityTyping | one | typedEntity | | | Association linking this entity to its declared type. |

## Open questions

None.
