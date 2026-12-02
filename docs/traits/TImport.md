# TImport

## Purpose

An import association between two entities: an importing entity
(`TWithImports`) and an imported entity (`TImportable`).

## Used by

- [Import](../entities/Import.md) (directly).

Extends [TAssociation](TAssociation.md), which brings
[TSourceEntity](TSourceEntity.md) and `TAssociationMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| importedEntity | TImportable | one | incomingImports | | | Imported entity (the target of the association). |
| importingEntity | TWithImports | one | imports | | | Importing entity (the source of the association). |

## Open questions

None.
