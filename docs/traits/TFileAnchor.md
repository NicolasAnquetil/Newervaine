# TFileAnchor

## Purpose

Famix comment: "This offers a source anchor that connects a sourced entity to
a file through a relative path stored in the fileName. In addition, the
source can be further specified with a startLine and an endLine number in the
file."

## Used by

- Through [TIndexedFileNavigation](TIndexedFileNavigation.md), which extends
  it: [IndexedFileAnchor](../entities/IndexedFileAnchor.md). No entity
  implements it directly.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| correspondingFile | `TFile` | one | | | | Famix comment: "File associated to this source anchor". `TFile` is a trait that no FamixJava entity implements. |
| encoding | String | one | | | | Famix comment: "A string representing the encoding of a file". |
| fileName | String | one | | | | Famix comment: "Name of the source file". |

## Open questions

None.
