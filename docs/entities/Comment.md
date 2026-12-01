# Comment

## Purpose

One comment, in the sense of programming-language comments, attached to a
sourced entity. The commented entity is its container (`commentedEntity`).

## In Java

A Java comment (JLS 3.7): end-of-line `//`, traditional `/* */`, or Javadoc
`/** */` (a traditional comment by syntax). Famix makes no distinction
between these forms: a `Comment` has a `content` string and, like any sourced
entity, a source anchor locating it in the file (positions count bytes).

```java
/** Counts things. */      // Comment on Class Counter
class Counter {
    int n;                  // Comment on Attribute n
}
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
| fanIn | Number | one | | yes | | Number of incoming dependencies (metric). |
| fanOut | Number | one | | yes | | Number of outgoing dependencies (metric). |
| isDead | Boolean | one | | yes | | Dead entity (metric). |
| isRoot | Boolean | one | | yes | | Root of the containment tree (metric). |
| numberOfContainedEntities | Number | one | | yes | | Metric. |
| numberOfDeadChildren | Number | one | | yes | | Metric. |
| numberOfExternalClients | Number | one | | yes | | Metric. |
| numberOfExternalProviders | Number | one | | yes | | Metric. |
| numberOfInternalClients | Number | one | | yes | | Metric. |
| numberOfInternalProviders | Number | one | | yes | | Metric. |

## Inherited properties

From [TComment](../traits/TComment.md): `commentedEntity` (one
[TWithComments](../traits/TWithComments.md), container, opposite `comments`:
the commented entity), `content` (String).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [SourcedEntity](SourcedEntity.md) (no trait): `numberOfJavaNullChecks`
(derived metric).

## Open questions

- `content`: Famix does not say whether it includes the comment delimiters
  (`//`, `/*`, `*/`) or only the text, nor how it relates to `sourceText`.
- `commentedEntity`: Famix does not say which entity owns a comment that sits
  between members or at the top of a file (not directly on a
  [TWithComments](../traits/TWithComments.md) entity).
