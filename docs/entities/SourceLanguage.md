# SourceLanguage

## Purpose

The programming language in which entities are written ([TSourceLanguage](../traits/TSourceLanguage.md)); for FamixJava, Java. It is used to dispatch entity actions that depend on the language.

## In Java

The language Java itself: the Famix method `name` answers `'Java'`
(`isJava` is true). It does not correspond to a program element.

A model holds exactly one SourceLanguage, an instance of the Famix class
`FamixJavaSourceLanguage` (decision on #18). No entity is linked to it: no
FamixJava entity uses `TWithSourceLanguages`, the trait that would point to
it (see [TSourceLanguage](../traits/TSourceLanguage.md)).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TSourceLanguage](../traits/TSourceLanguage.md).
- Subclasses: none.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| name | String | one | | yes | | The name of the language; always `'Java'`. |

## Inherited properties

- [TSourceLanguage](../traits/TSourceLanguage.md): `sourcedEntities` (many,
  opposite `declaredSourceLanguage`, derived).

## Open questions

None.
