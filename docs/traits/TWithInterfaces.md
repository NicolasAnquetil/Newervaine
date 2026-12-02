# TWithInterfaces

## Purpose

Abstract: an entity that can contain interfaces (packages, methods, classes...).

## Used by

Directly: `ContainerEntity`, hence [Package](../entities/Package.md), [Method](../entities/Method.md) and its subclasses [Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md), [Type](../entities/Type.md) and its subclasses ([Class](../entities/Class.md), [Interface](../entities/Interface.md), [Enum](../entities/Enum.md), [Exception](../entities/Exception.md), [PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md)).

Extends [TWithTypes](TWithTypes.md). This trait is declared among the Java
entities (`famixjavaentities/`), not among the generic Famix traits.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None of its own: the contained interfaces are among the `types` of
[TWithTypes](TWithTypes.md).

## Open questions

None.
