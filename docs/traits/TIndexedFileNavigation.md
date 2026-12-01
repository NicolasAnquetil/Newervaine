# TIndexedFileNavigation

## Purpose

Extends [TFileAnchor](TFileAnchor.md) with a start and an end position, so that an anchor designates a part of a file. Positions count bytes of the file.

## Used by

- [IndexedFileAnchor](../entities/IndexedFileAnchor.md) (directly).

## Properties

Inherited from [TFileAnchor](TFileAnchor.md): `correspondingFile`,
`encoding`, `fileName`.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| endPos | Number | one | | | | Stop position in the source, in bytes: the last byte of the element (inclusive). |
| startPos | Number | one | | | | Start position in the source, in bytes; counting starts at 1. |

## Open questions

None.
