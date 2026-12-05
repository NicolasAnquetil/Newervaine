# AnnotationTypeAttribute

## Purpose

An attribute defined in an annotation type. In Java, annotation type
attributes have a specific syntax and use. When an annotation is used, an
annotation instance is created that points back to its annotation type; the
instance has attributes that are annotation instance attributes and point back
to their annotation type attributes.

## In Java

An element of an annotation interface (JLS 9.6.1), declared like a method
without parameters.

```java
public @interface MyAnno {
    int id();                                   // AnnotationTypeAttribute id, typing int
    String synopsis();                          // AnnotationTypeAttribute synopsis
    String engineer() default "[unassigned]";   // element with a default (JLS 9.6.2)
}
```

What the metamodel offers:

- The declaring annotation type: `parentType` (from
  [TAttribute](../traits/TAttribute.md)), aliased by `parentAnnotationType`.
- The type of the element: `typing`, an association to a type
  ([TTypedEntity](../traits/TTypedEntity.md)).
- The default value (JLS 9.6.2): no property. The Famix comment of
  [TAnnotationTypeAttribute](../traits/TAnnotationTypeAttribute.md) shows
  `default` clauses in its example but the metamodel stores nothing for them:
  a model does not hold the default value (accepted on #18).
- The uses of the element in annotations: `annotationAttributeInstances`, the
  [AnnotationInstanceAttribute](AnnotationInstanceAttribute.md)s that hold its
  value in actual annotations.
- Annotations on the element: `annotationInstances`.
- It is not an [Attribute](Attribute.md) (field, JLS 8.3): the two are
  different subclasses of [Variable](Variable.md).

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TAnnotationTypeAttribute](../traits/TAnnotationTypeAttribute.md),
  [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `AnnotationTypeAttribute` declares itself, from no trait (11):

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
| parentAnnotationType | AnnotationType | one | | yes | | An alias pointing to the AnnotationType that defines this attribute. |

## Inherited properties

From [TAnnotationTypeAttribute](../traits/TAnnotationTypeAttribute.md):
`annotationAttributeInstances` (many `TAnnotationInstanceAttribute`, opposite
`annotationTypeAttribute`, derived: the usages of this attribute in actual
annotation instances).

From [TAttribute](../traits/TAttribute.md): `parentType` (one
`TWithAttributes`, container, opposite `attributes`: the declaring type),
`hierarchyNestingLevel` (derived).

From [TStructuralEntity](../traits/TStructuralEntity.md), through its
super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`,
  opposite `candidates`), and derived `accessors`, `numberOfAccesses`,
  `numberOfAccessingClasses`, `numberOfAccessingMethods`,
  `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`,
  opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`,
  `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
  `sourceText`.

From [TWithComments](../traits/TWithComments.md): `comments` (many
`TComment`, opposite `commentedEntity`, derived), `hasComments`,
`numberOfComments`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`,
opposite `receiver`, derived), from
[TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and
`numberOfAnnotationInstances`, from
[TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From
[SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
