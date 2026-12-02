# TReferenceable

## Purpose

Abstract: an entity that can be the target of a [Reference](../entities/Reference.md).
It is usually a type but, depending on the language, it can be other things
such as methods, functions, and even modules or packages in the case of
Python. Famix history: the opposite used to be `referredType`; it was extended
to any kind of entity because in Python methods, functions, classes, modules,
packages and lambdas can be referenced, and in Java methods can be referenced.

## In Java

A type that a method manipulates as a variable, see
[Reference](../entities/Reference.md):

```java
void a() { B.aStaticMethod(); }   // a Reference to the class B; B is referenceable
```

In FamixJava only types have this trait; methods and variables do not.

## Used by

Via [TType](TType.md): [Type](../entities/Type.md) and its subclasses
[Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Enum](../entities/Enum.md), [Exception](../entities/Exception.md),
[PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md),
[TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md), [ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md). No entity implements it directly.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| incomingReferences | TReference | many | referredEntity | yes | | References to this entity by other entities. |

## Open questions

None.
