# TPackageable

## Purpose

An entity that can be contained in a package ([TPackage](TPackage.md)).

## Used by

Directly: [AnnotationType](../entities/AnnotationType.md),
[Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Package](../entities/Package.md). Via a superclass:
[Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| parentPackage | TPackage | one | childEntities | | yes | Package containing the entity in the code structure (if applicable). |

## Open questions

None.
