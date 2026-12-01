# TSourceEntity

## Purpose

Famix comment: "models any fact in a program source and it is the superclass
(root class) of all source code entities and their relationships. It is a
FamixTEntity and it can hold comments, a source anchor and a source
language."

## Used by

- [SourcedEntity](../entities/SourcedEntity.md) (directly), hence every
  entity below it (`NamedEntity`, `Comment`, `AnnotationInstance`, ...).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfLinesOfCode | Number | one | | | | Number of lines of code of the entity (no Famix comment). |
| numberOfLinesOfCodeWithMoreThanOneCharacter | Number | one | | yes | | Lines of code with more than one character (derived metric; no Famix comment). |
| sourceAnchor | TSourceAnchor | one | element | yes | | "SourceAnchor entity linking to the original source code for this entity"; opposite of `SourceAnchor.element`. |
| sourceText | String | one | | yes | | Text of the entity in the source, computed from `sourceAnchor` (no Famix comment). |

## Open questions

1. The Famix comment says the trait can hold comments and a source language,
   but the trait declares neither (`comments` comes from `TWithComments`; no
   source-language property here).
2. `sourceAnchor` is flagged derived although `SourceAnchor.element` is the
   non-derived side.
