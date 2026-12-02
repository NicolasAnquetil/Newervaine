# TWithAnnotationInstances

## Purpose

Abstract: an entity that can carry annotations. It holds the set of
annotations associated to the entity.

## In Java

The annotations written on a declaration (JLS 9.7, 9.7.4), see
[AnnotationInstance](../entities/AnnotationInstance.md).

```java
@Deprecated class A {       // annotationInstances of A: @Deprecated
    @Override public String toString() { return ""; }   // annotationInstances of the method
}
```

## Used by

Directly: [NamedEntity](../entities/NamedEntity.md) and
[Exception](../entities/Exception.md). Hence all subclasses of `NamedEntity`:
[ContainerEntity](../entities/ContainerEntity.md) and so
[Package](../entities/Package.md), [Method](../entities/Method.md) (with
[Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md)),
[Type](../entities/Type.md) (with [Class](../entities/Class.md),
[Interface](../entities/Interface.md), [Enum](../entities/Enum.md),
[PrimitiveType](../entities/PrimitiveType.md),
[AnnotationType](../entities/AnnotationType.md), [ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md)); and
[Variable](../entities/Variable.md) with [Attribute](../entities/Attribute.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md),
[EnumValue](../entities/EnumValue.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[LocalVariable](../entities/LocalVariable.md),
[Parameter](../entities/Parameter.md),
[UnknownVariable](../entities/UnknownVariable.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| annotationInstances | [TAnnotationInstance](TAnnotationInstance.md) | many | annotatedEntity | yes | | The set of annotations associated to the entity. |
| numberOfAnnotationInstances | Number | one | | yes | | The number of annotation instances defined in the class or in any of its methods. |

`numberOfAnnotationInstances` is also declared by `TMethodMetrics`: the
inventory lists it for [Method](../entities/Method.md),
[Initializer](../entities/Initializer.md) and [ParametricMethod](../entities/ParametricMethod.md) as provided
by both traits. Famix computes the one of `TWithAnnotationInstances` as the
size of `annotationInstances` plus the `numberOfAnnotationInstances` of the
contained entities that are also `TWithAnnotationInstances`.

Famix also defines methods that are not properties: `isAnnotated`,
`isAnnotatedWith:`, `annotationInstanceNamed:`, `annotationTypes` (the types
of the annotation instances) and `allAnnotationInstances` (those of the entity
and of its `methods`).

## Open questions

None.
