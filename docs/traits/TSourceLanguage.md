# TSourceLanguage

## Purpose

The programming language in which an entity is written. It is used to dispatch entity actions that depend on the language (for example, formatting a source text). The entities written in it are reachable through `sourcedEntities`; the name is declared by [SourceLanguage](../entities/SourceLanguage.md).

## Used by

- [SourceLanguage](../entities/SourceLanguage.md) (directly).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| sourcedEntities | `TWithSourceLanguages` | many | declaredSourceLanguage | yes | | The entities explicitly declared as written in this language. `TWithSourceLanguages` is a trait that no FamixJava entity implements. |

## Open questions

None.
