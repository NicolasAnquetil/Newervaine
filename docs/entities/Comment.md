# Comment

## Purpose

One comment, in the sense of programming-language comments, attached to a
sourced entity. The commented entity is its container (`commentedEntity`).

## In Java

A Java comment (JLS 3.7): end-of-line `//`, traditional `/* */`, or Javadoc
`/** */` (a traditional comment by syntax). Famix makes no distinction
between these forms: the text of a `Comment` is the text of its source anchor (`sourceText`,
derived), delimiters included (`//`, `/*`, `*/`); there is no `content`. Like
any sourced entity, a `Comment` has a source anchor locating it in the file
(positions count bytes).

```java
// end-of-line form
/* traditional form */
/** Javadoc form. */
```

## Hierarchy

- Superclass: [SourcedEntity](SourcedEntity.md).
- Traits: [TComment](../traits/TComment.md).
- Subclasses: none.

## Properties

Properties `Comment` declares itself, with no trait (all metrics, all
derived):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

## Inherited properties

From [TComment](../traits/TComment.md): `commentedEntity` (one
[TWithComments](../traits/TWithComments.md), container, opposite `comments`:
the commented entity), `content` (String; not written: Moose 14 has no such property).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [SourcedEntity](SourcedEntity.md) (no trait): `numberOfJavaNullChecks`
(derived metric).

## Open questions

None.
