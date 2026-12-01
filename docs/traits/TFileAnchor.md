# TFileAnchor

## Purpose

A source anchor that connects a sourced entity to a file through a path, relative to the root of the analysed project, stored in `fileName`. The part of the file concerned is given by the entities using the trait (see [TIndexedFileNavigation](TIndexedFileNavigation.md)).

## Used by

- Through [TIndexedFileNavigation](TIndexedFileNavigation.md), which extends
  it: [IndexedFileAnchor](../entities/IndexedFileAnchor.md). No entity
  implements it directly.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| correspondingFile | `TFile` | one | | | | File associated to this anchor. Not used in FamixJava (`TFile` is implemented by no FamixJava entity). |
| encoding | String | one | | | | Encoding of the file. |
| fileName | String | one | | | | Name of the source file: its path relative to the root of the analysed project. |

## Open questions

None.
