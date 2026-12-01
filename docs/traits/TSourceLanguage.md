# TSourceLanguage

## Purpose

Famix comment: "FamixTSourceLanguage represents the programming language in
which an entity is written. It is used for dispatching entity actions for
specific languages. For example, formatting a source text will be performed
according to the language. A project may have multiple languages." and "A
source language has a name and entities that are written in this language."

## Used by

- [SourceLanguage](../entities/SourceLanguage.md) (directly).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| sourcedEntities | `TWithSourceLanguages` | many | declaredSourceLanguage | yes | | Famix comment: "References to the entities saying explicitly that are written in this language." `TWithSourceLanguages` is a trait that no FamixJava entity implements. |

## Open questions

None.
