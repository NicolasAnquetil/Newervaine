# TImportable

## Purpose

An entity that can be the target of imports ([TImport](TImport.md)).

## Used by

Directly: [Class](../entities/Class.md), [Enum](../entities/Enum.md),
[Interface](../entities/Interface.md), [Method](../entities/Method.md),
[Package](../entities/Package.md). Via a superclass:
[Exception](../entities/Exception.md),
[Initializer](../entities/Initializer.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| incomingImports | TImport | many | importedEntity | yes | | List of imports of this entity. |

## Open questions

None.
