# TIndexedFileNavigation

## Purpose

No Famix trait comment. It extends [TFileAnchor](TFileAnchor.md) with a start
and an end position, so that an anchor designates a part of a file.

## Used by

- [IndexedFileAnchor](../entities/IndexedFileAnchor.md) (directly).

## Properties

Inherited from [TFileAnchor](TFileAnchor.md): `correspondingFile`,
`encoding`, `fileName`.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| endPos | Number | one | | | | Famix comment: "Stop position in the source". |
| startPos | Number | one | | | | Famix comment: "Start position in the source". |

## Open questions

None.
