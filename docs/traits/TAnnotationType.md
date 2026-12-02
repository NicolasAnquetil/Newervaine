# TAnnotationType

## Purpose

Represents the type of an annotation. In Java an annotation has an explicit
type. An annotation type can have a container in which it resides.

## In Java

An annotation interface (JLS 9.6), see
[AnnotationType](../entities/AnnotationType.md).

```java
public @interface MyAnno { }   // annotation type; its uses are its instances
```

## Used by

[AnnotationType](../entities/AnnotationType.md) (directly).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| annotationTypesContainer | [TWithAnnotationTypes](TWithAnnotationTypes.md) | one | definedAnnotationTypes | | yes | Container in which an AnnotationType may reside. |
| instances | [TAnnotationInstance](TAnnotationInstance.md) | many | annotationType | yes | | Annotations of this type. |

## Open questions

None.
