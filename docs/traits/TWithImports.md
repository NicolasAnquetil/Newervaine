# TWithImports

## Purpose

An entity that imports other entities, through [TImport](TImport.md)
associations.

## Used by

Directly: [Class](../entities/Class.md), [Enum](../entities/Enum.md),
[Interface](../entities/Interface.md). Via a superclass:
[Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| imports | TImport | many | importingEntity | yes | | The imports made by the entity (no Famix comment on the property). |

## Open questions

None.
