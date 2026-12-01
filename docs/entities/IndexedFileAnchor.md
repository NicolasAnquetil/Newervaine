# IndexedFileAnchor

## Purpose

An anchor designating a part of a file by start and end positions. No Famix
class comment; the meaning comes from [TFileAnchor](../traits/TFileAnchor.md)
(a source anchor "that connects a sourced entity to a file through a relative
path stored in the fileName") and
[TIndexedFileNavigation](../traits/TIndexedFileNavigation.md) (start and end
positions).

## In Java

A `.java` file (`fileName`, with its `encoding`) and the range
(`startPos` to `endPos`) occupied by the element in that file.

```java
// file p/A.java
class A { int f; }   // Class A: fileName 'p/A.java'; Attribute f: same file, a sub-range
```

## Hierarchy

- Superclass: [SourceAnchor](SourceAnchor.md).
- Traits: [TIndexedFileNavigation](../traits/TIndexedFileNavigation.md)
  (extends [TFileAnchor](../traits/TFileAnchor.md)).
- Subclasses: none.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared: all properties come from traits.

## Inherited properties

- [TFileAnchor](../traits/TFileAnchor.md): `fileName` (name of the source
  file), `encoding` (encoding of the file), `correspondingFile` (file
  associated to this anchor).
- [TIndexedFileNavigation](../traits/TIndexedFileNavigation.md): `startPos`,
  `endPos` (start and stop position in the source).
- [TSourceAnchor](../traits/TSourceAnchor.md) (through
  [SourceAnchor](SourceAnchor.md)): `element` (opposite `sourceAnchor`),
  `lineCount` (derived).

## Open questions

1. Famix comments say only "start/stop position in the source". Famix
   methods suggest 1-based character indices (`startPos` defaults to 1, the
   file stream is positioned at `startPos - 1`), but nothing states whether
   `endPos` is inclusive, nor whether positions count characters or bytes of
   the file's `encoding`.
2. `fileName` is "a relative path" (`TFileAnchor` comment) but relative to
   what is not stated, and the same comment speaks of `startLine` / `endLine`
   while the properties are `startPos` / `endPos`.
3. `correspondingFile` has type `TFile`, which no FamixJava entity
   implements: can it be set in a FamixJava model?
