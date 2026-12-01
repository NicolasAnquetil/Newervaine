# TSourceAnchor

## Purpose

A pointer to a source. The source can be identified in several ways, as specified by the entities using the trait. The entity the anchor points for is reachable through `element`.

## Used by

- [SourceAnchor](../entities/SourceAnchor.md) (directly), hence
  [SourceTextAnchor](../entities/SourceTextAnchor.md) and
  [IndexedFileAnchor](../entities/IndexedFileAnchor.md).
- Extended by [THasImmediateSource](THasImmediateSource.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| element | [TSourceEntity](TSourceEntity.md) | one | sourceAnchor | | | The entity this anchor is a source pointer for; opposite of `sourceAnchor`. |
| lineCount | Number | one | | yes | | Number of lines in the source text. |

## Open questions

None.
