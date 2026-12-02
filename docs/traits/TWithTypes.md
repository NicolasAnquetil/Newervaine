# TWithTypes

## Purpose

Abstract: an entity that contains (declares) types. Types are usually contained
in a package, but they can also be contained in a class or a method (in Java,
for inner classes for example).

## In Java

A package declares top-level types (JLS 7.6), a class or interface declares
member types (JLS 8.5, 9.5), and a method body can declare local classes
(JLS 14.3).

## Used by

Via [TWithClasses](TWithClasses.md) and [TWithInterfaces](TWithInterfaces.md),
implemented by `ContainerEntity`: all its subclasses, that is [Package](../entities/Package.md), [Method](../entities/Method.md) and its subclasses [Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md), [Type](../entities/Type.md) and its subclasses ([Class](../entities/Class.md), [Interface](../entities/Interface.md), [Enum](../entities/Enum.md), [Exception](../entities/Exception.md), [PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md)).
[Exception](../entities/Exception.md) also implements it directly.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| types | [TType](TType.md) | many | typeContainer | yes | | Types contained (declared) in this entity, if any. |

## Open questions

None.
