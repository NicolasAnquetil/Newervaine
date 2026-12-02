# TWithClasses

## Purpose

Abstract: an entity that contains classes. Classes are usually seen as types
from the point of view of a container; there may be other types which are not
seen as classes.

## Used by

Directly: `ContainerEntity`, hence [Package](../entities/Package.md), [Method](../entities/Method.md) and its subclasses [Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md), [Type](../entities/Type.md) and its subclasses ([Class](../entities/Class.md), [Interface](../entities/Interface.md), [Enum](../entities/Enum.md), [Exception](../entities/Exception.md), [PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md)).

Extends [TWithTypes](TWithTypes.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfClasses | Number | one | | yes | | The number of classes in a package. |

Famix also defines a derived `classes` property (the contained types that are
classes) on `FamixTWithClasses`; VerveineJ does not declare it.

## Open questions

None.
