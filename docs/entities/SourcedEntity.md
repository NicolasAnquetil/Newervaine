# SourcedEntity

## Purpose

Abstract root of the entities that stand for a fact in the program source. Famix
comment (trait [TSourceEntity](../traits/TSourceEntity.md)): it models "any
fact in a program source" and can hold a source anchor. Famix has no class
comment on `FamixJavaSourcedEntity` itself.

## In Java

Anything with a place in the source text: named elements (see
[NamedEntity](NamedEntity.md)), comments and annotation instances.

```java
@Deprecated          // AnnotationInstance, with AnnotationInstanceAttribute for its values
/** Doc. */          // Comment
class A { }          // Class (a NamedEntity)
```

Subclasses: [NamedEntity](NamedEntity.md), `Comment`,
[AnnotationInstance](AnnotationInstance.md), [AnnotationInstanceAttribute](AnnotationInstanceAttribute.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TSourceEntity](../traits/TSourceEntity.md).
- Subclasses: [NamedEntity](NamedEntity.md), `Comment`, [AnnotationInstance](AnnotationInstance.md),
  [AnnotationInstanceAttribute](AnnotationInstanceAttribute.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfJavaNullChecks | Number | one | | yes | | Derived metric: number of null checks (no Famix comment). |

## Inherited properties

From [TSourceEntity](../traits/TSourceEntity.md), redeclared here:
`sourceAnchor` (location in the source; opposite `element`),
`sourceText` (derived, text from the anchor), `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter` (derived).

## Open questions

None.
