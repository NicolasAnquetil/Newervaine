# SourceTextAnchor

## Purpose

An anchor that holds the source text itself. No Famix class comment; see
[THasImmediateSource](../traits/THasImmediateSource.md): the source code of
the entity is "stored directly into its sourceAnchor".

## In Java

The text of a Java element (for example a method declaration) stored in the
anchor instead of a file location.

```java
int twice(int x) { return 2 * x; }   // source = this text
```

## Hierarchy

- Superclass: [SourceAnchor](SourceAnchor.md).
- Traits: [THasImmediateSource](../traits/THasImmediateSource.md).
- Subclasses: none.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared: `source` comes from a trait.

## Inherited properties

- [THasImmediateSource](../traits/THasImmediateSource.md): `source` (String,
  the actual source code of the source entity).
- [TSourceAnchor](../traits/TSourceAnchor.md) (through
  [SourceAnchor](SourceAnchor.md)): `element` (opposite `sourceAnchor`),
  `lineCount` (derived).

## Open questions

None.
