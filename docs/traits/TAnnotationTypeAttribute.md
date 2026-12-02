# TAnnotationTypeAttribute

## Purpose

Models the attribute defined in an annotation type. In Java, annotation type
attributes have a specific syntax and use. When an annotation is used, an
annotation instance is created that points back to the annotation type; the
instance has attributes that are annotation instance attributes and point back
to their annotation type attributes.

## In Java

An element of an annotation interface (JLS 9.6.1), see
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md).

```java
public @interface MyAnno {
    int id();                                   // id, synopsis, engineer: annotation type attributes
    String synopsis();
    String engineer() default "[unassigned]";
}
```

## Used by

[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) (directly).

## Properties

Extends [TAttribute](TAttribute.md), which gives it `parentType`,
`hierarchyNestingLevel` and, through [TStructuralEntity](TStructuralEntity.md),
`name`, `typing`, `incomingAccesses`, `isStub` and the source anchor.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| annotationAttributeInstances | [TAnnotationInstanceAttribute](TAnnotationInstanceAttribute.md) | many | annotationTypeAttribute | yes | | A collection of AnnotationInstanceAttribute which hold the usages of this attribute in actual AnnotationInstances. |

## Open questions

None.
