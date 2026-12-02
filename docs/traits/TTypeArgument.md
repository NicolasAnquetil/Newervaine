# TTypeArgument

## Purpose

Abstract: a type that can be the source of a concretization. Entities using
this trait should also use [TType](TType.md).

## In Java

A type argument (JLS 4.5.1) of a parameterized type: a type, a type variable
or a wildcard. Java does not allow a primitive type as a type argument
(JLS 4.5.1); the metamodel gives the trait to
[PrimitiveType](../entities/PrimitiveType.md) all the same.

```java
List<String> a;               // String: a type argument (Class)
List<T> b;                    // T: a type argument (TypeParameter)
List<? extends Number> c;     // ? extends Number: a type argument (Wildcard)
```

## Used by

Directly: [Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Enum](../entities/Enum.md), [AnnotationType](../entities/AnnotationType.md),
[PrimitiveType](../entities/PrimitiveType.md),
[TypeParameter](../entities/TypeParameter.md),
[Wildcard](../entities/Wildcard.md). Through `Class`:
[Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md); through `Interface`:
[ParametricInterface](../entities/ParametricInterface.md).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| outgoingConcretizations | [TConcretization](TConcretization.md) | many | typeArgument | yes | | Concretizations where this type is the type argument. |

## Open questions

None.
