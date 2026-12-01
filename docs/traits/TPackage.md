# TPackage

## Purpose

Represents a package in the source language: it provides a means to group
entities, without any bearing on lexical scoping.

## Used by

- [Package](../entities/Package.md) (directly).

Extends [TNamedEntity](TNamedEntity.md), [TCanBeStub](TCanBeStub.md) and
`TEntityMetaLevelDependency` (external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| childEntities | TPackageable | many | parentPackage | yes | | The entities contained in the package (no Famix comment on the property). |
| weightedMethodCount | Number | one | | yes | | The sum of the complexity in a package. |

Famix defines `numberOfClientPackages` and `relativeImportanceForSystem` on
`FamixTPackage`, while VerveineJ declares them on [Package](../entities/Package.md).

## Open questions

None.
