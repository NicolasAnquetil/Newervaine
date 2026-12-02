# TAnnotationInstanceAttribute

## Purpose

Models the actual value of an attribute in an annotation instance.

## In Java

An element-value pair of an annotation (JLS 9.7.1), see
[AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md).

```java
@Test(timeout = 500)    // timeout = 500 is an annotation instance attribute
void t() { }
```

## Used by

[AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md)
(directly).

## Properties

Extends `TEntityMetaLevelDependency`, which comes from outside the metamodel
sources (properties unknown).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| annotationTypeAttribute | [TAnnotationTypeAttribute](TAnnotationTypeAttribute.md) | one | annotationAttributeInstances | | | This corresponds to the type of the attribute in an AnnotationInstance. |
| parentAnnotationInstance | [TAnnotationInstance](TAnnotationInstance.md) | one | attributes | | yes | The instance of the annotation in which the attribute is used. |
| value | String | one | | | | Actual value of the attribute used in an annotation. |

The metamodel declares `value` as `String`; Famix declares it `Object`.

## Open questions

None.
