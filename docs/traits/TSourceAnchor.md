# TSourceAnchor

## Purpose

Famix comment: "FamixTSourceAnchor is an abstract class representing a
pointer to a source. The source can be identified in multiple ways as
specified by the subclasses. The famix entity that this class is a source
pointer for, is accessible via element property."

## Used by

- [SourceAnchor](../entities/SourceAnchor.md) (directly), hence
  [SourceTextAnchor](../entities/SourceTextAnchor.md) and
  [IndexedFileAnchor](../entities/IndexedFileAnchor.md).
- Extended by [THasImmediateSource](THasImmediateSource.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| element | [TSourceEntity](TSourceEntity.md) | one | sourceAnchor | | | Famix comment: "Enable the accessibility to the famix entity that this class is a source pointer for". Opposite of `sourceAnchor`. |
| lineCount | Number | one | | yes | | Famix comment: "The number of lines in the source text". |

## Open questions

None.
