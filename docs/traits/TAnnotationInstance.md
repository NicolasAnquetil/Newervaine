# TAnnotationInstance

## Purpose

An instance of an annotation type. It links an annotation type to an actual
entity.

## In Java

An annotation applied to a declaration (JLS 9.7), see
[AnnotationInstance](../entities/AnnotationInstance.md).

```java
@Test(timeout = 500)    // annotation instance of the annotation type Test
void t() { }
```

## Used by

[AnnotationInstance](../entities/AnnotationInstance.md) (directly).

## Properties

Extends `TEntityMetaLevelDependency`, which comes from outside the metamodel
sources (properties unknown).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| annotatedEntity | [TWithAnnotationInstances](TWithAnnotationInstances.md) | one | annotationInstances | | | The NamedEntity on which the annotation occurs. |
| annotationType | [TAnnotationType](TAnnotationType.md) | one | instances | | | Refers to the type of an annotation. |
| attributes | [TAnnotationInstanceAttribute](TAnnotationInstanceAttribute.md) | many | parentAnnotationInstance | yes | | The actual values of the attributes in an annotation instance. |

## Open questions

None.
