# TComment

## Purpose

Represents one comment (in the sense of programming-language comments) for
any sourced entity. The commented entity is called the container.

## Used by

- [Comment](../entities/Comment.md) (directly).

Extends [TSourceEntity](TSourceEntity.md) and `TEntityMetaLevelDependency`
(external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| commentedEntity | TWithComments | one | comments | | yes | Source code commented by the comment. |
| content | String | one | | | | Not written: Moose 14 (Famix) has no such property; the text is `sourceText`, from the source anchor. |

## Open questions

None.
