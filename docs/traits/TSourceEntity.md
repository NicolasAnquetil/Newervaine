# TSourceEntity

## Purpose

Famix comment: "models any fact in a program source and it is the superclass
(root class) of all source code entities and their relationships. It is a
FamixTEntity and it can hold comments, a source anchor and a source
language."

## Used by

- [SourcedEntity](../entities/SourcedEntity.md) (directly), hence every
  entity below it (`NamedEntity`, `Comment`, [AnnotationInstance](../entities/AnnotationInstance.md), ...).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfLinesOfCode | Number | one | | | | The number of lines of code in a method. |
| numberOfLinesOfCodeWithMoreThanOneCharacter | Number | one | | yes | | Essentially the numberOfLinesOfCode metric, but it only counts the lines with more than one non-whitespace character. Useful to compare the density of other metrics on a line of code: depending on the formatting style, a Java curly brace can be inline or on a separate line, and this metric rules these cases out for normalisation. |
| sourceAnchor | TSourceAnchor | one | element | yes | | "SourceAnchor entity linking to the original source code for this entity"; the automatic opposite of `SourceAnchor.element`. The range it covers for each entity: see [IndexedFileAnchor](../entities/IndexedFileAnchor.md). |
| sourceText | String | one | | yes | | Text of the entity in the source, Source code of the entity: empty for a stub or an entity without source anchor, else the text of its `sourceAnchor`. |

## Open questions

None.
