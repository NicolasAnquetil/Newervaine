# IndexedFileAnchor

## Purpose

An anchor that connects an entity to a file, through a path relative to the root of the analysed project ([TFileAnchor](../traits/TFileAnchor.md)), and designates a part of it by start and end positions in bytes ([TIndexedFileNavigation](../traits/TIndexedFileNavigation.md)).

## In Java

A `.java` file (`fileName`, relative to the root of the analysed project,
with its `encoding`) and the range (`startPos` to `endPos`, in bytes, the
first byte being 1) occupied by the element in that file.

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

- [TFileAnchor](../traits/TFileAnchor.md): `fileName` (path of the source
  file, relative to the project root), `encoding` (encoding of the file), `correspondingFile` (not used in
  FamixJava).
- [TIndexedFileNavigation](../traits/TIndexedFileNavigation.md): `startPos`,
  `endPos` (start and stop position in the source).
- [TSourceAnchor](../traits/TSourceAnchor.md) (through
  [SourceAnchor](SourceAnchor.md)): `element` (opposite `sourceAnchor`),
  `lineCount` (derived).

## Open questions

1. Is `endPos` inclusive (the last byte of the element) or exclusive?
