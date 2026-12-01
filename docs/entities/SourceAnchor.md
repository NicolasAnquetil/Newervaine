# SourceAnchor

## Purpose

Abstract. A pointer from a model entity to its source, defined by [TSourceAnchor](../traits/TSourceAnchor.md). The source is identified in several ways, as specified by the subclasses.

## In Java

The location of a Java element in the analysed source, as specified by the
subclasses: a file and positions ([IndexedFileAnchor](IndexedFileAnchor.md))
or the source text itself ([SourceTextAnchor](SourceTextAnchor.md)).

```java
class A { }   // the Class A has a sourceAnchor designating this text
```

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TSourceAnchor](../traits/TSourceAnchor.md).
- Subclasses: [SourceTextAnchor](SourceTextAnchor.md),
  [IndexedFileAnchor](IndexedFileAnchor.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared: both properties come from a trait.

## Inherited properties

From [TSourceAnchor](../traits/TSourceAnchor.md): `element` (the entity the
anchor is a pointer for; opposite `sourceAnchor`), `lineCount` (derived; the
number of lines in the source text).

## Open questions

None.
