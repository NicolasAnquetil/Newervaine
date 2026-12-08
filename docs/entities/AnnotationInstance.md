# AnnotationInstance

## Purpose

An instance of an annotation type. It links an annotation type to an actual
entity.

## In Java

An annotation (JLS 9.7) applied to a declaration.

```java
@Deprecated                                  // marker annotation (JLS 9.7.2): no attribute
class A {
    @Test(timeout = 500)                     // normal annotation (JLS 9.7.1): one AnnotationInstanceAttribute
    void t() { }
    @SuppressWarnings("unchecked")           // single-element annotation (JLS 9.7.3)
    void u() { }
}
```

What the metamodel offers:

- The annotated entity: `annotatedEntity`, one
  [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md), that is
  one [NamedEntity](NamedEntity.md). So annotations can be carried by packages,
  types (classes, interfaces, enums, annotation types: meta-annotations),
  methods, fields, enum constants, annotation type elements, parameters and
  local variables, that is by every subclass of `NamedEntity`.
- The type of the annotation: `annotationType`, one
  [AnnotationType](AnnotationType.md).
- The values given to the elements: `attributes`, the
  [AnnotationInstanceAttribute](AnnotationInstanceAttribute.md)s. The three
  forms of annotations (JLS 9.7.1 to 9.7.3) are not distinguished by the
  metamodel: a marker annotation has no attribute, the others have one per
  element given.
- Annotations on type uses (JLS 9.7.4, e.g. `List<@NonNull String>`): an
  [EntityTyping](EntityTyping.md) is not a `NamedEntity`, so it cannot be the
  `annotatedEntity`. The metamodel has no entity for a type use.
- Annotations on a package (JLS 7.4.1, `package-info.java`): `Package` is a
  `NamedEntity`, so it has `annotationInstances`.
- An annotation instance is not a `NamedEntity`: it has no `annotationInstances`
  of its own.
- Famix methods (not properties): `name` is `@` followed by the name of the
  annotation type, ` on ` and the name of the annotated entity (`undefined`
  when there is none); `mooseNameOn:` writes the mooseName of the annotation
  type, the `value`s of the attributes between parentheses separated by
  commas, a dash and the mooseName of the annotated entity.
- Its `sourceAnchor` covers the whole annotation, `@` and parentheses
  included (`@Retry(times = 3)`). The anchor of the annotated entity starts
  at its first annotation (see [IndexedFileAnchor](IndexedFileAnchor.md)),
  so the two overlap (decision on #18).
- An enum constant or a class literal in its attribute values is an Access
  or a Reference whose source is the AnnotationInstance (decision on #18;
  see [AnnotationInstanceAttribute](AnnotationInstanceAttribute.md)). The
  metamodel does not allow it yet: AnnotationInstance uses neither
  `TWithAccesses` nor `TWithReferences`
  ([moosetechnology/Famix#1163](https://github.com/moosetechnology/Famix/issues/1163)).

## Hierarchy

- Superclass: [SourcedEntity](SourcedEntity.md).
- Traits: [TAnnotationInstance](../traits/TAnnotationInstance.md).
- Subclasses: none.

## Properties

Properties `AnnotationInstance` declares itself, from no trait (10):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

## Inherited properties

From [TAnnotationInstance](../traits/TAnnotationInstance.md):
`annotatedEntity` (one `TWithAnnotationInstances`, opposite
`annotationInstances`: the entity on which the annotation occurs),
`annotationType` (one `TAnnotationType`, opposite `instances`),
`attributes` (many `TAnnotationInstanceAttribute`, opposite
`parentAnnotationInstance`, derived).

From [TSourceEntity](../traits/TSourceEntity.md), through
[SourcedEntity](SourcedEntity.md): `sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`. From
`SourcedEntity` (no trait): `numberOfJavaNullChecks` (derived).

## Open questions

None.
