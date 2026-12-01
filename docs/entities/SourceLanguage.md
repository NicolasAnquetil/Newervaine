# SourceLanguage

## Purpose

The programming language in which entities are written (see
[TSourceLanguage](../traits/TSourceLanguage.md): "It is used for dispatching
entity actions for specific languages"). No Famix class comment on
`FamixJavaSourceLanguage`.

## In Java

The language Java itself: the Famix method `name` answers `'Java'`
(`isJava` is true). It does not correspond to a program element.

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TSourceLanguage](../traits/TSourceLanguage.md).
- Subclasses: none.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| name | String | one | | yes | | Famix comment: "The name of the language"; the method answers `'Java'`. |

## Inherited properties

- [TSourceLanguage](../traits/TSourceLanguage.md): `sourcedEntities` (many,
  opposite `declaredSourceLanguage`, derived).

## Open questions

None.
