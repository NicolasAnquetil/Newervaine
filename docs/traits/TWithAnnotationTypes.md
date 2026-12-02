# TWithAnnotationTypes

## Purpose

Abstract: an entity that is the container in which annotation types may be
declared.

## In Java

The scope in which an annotation interface (JLS 9.6) is declared: a package or
the body of a class or interface (member annotation interface).

```java
package p;                      // p contains MyAnno
@interface MyAnno { }
class A { @interface Inner { } }   // A contains Inner
```

## Used by

Directly: [ContainerEntity](../entities/ContainerEntity.md), hence
[Package](../entities/Package.md), [Method](../entities/Method.md) and its
subclasses [Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md),
[Type](../entities/Type.md) and its subclasses
([Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Enum](../entities/Enum.md), [Exception](../entities/Exception.md),
[PrimitiveType](../entities/PrimitiveType.md),
[AnnotationType](../entities/AnnotationType.md), [ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md)).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| definedAnnotationTypes | [TAnnotationType](TAnnotationType.md) | many | annotationTypesContainer | yes | | The container in which the AnnotationTypes may be declared. |

## Open questions

None.
