# TStructuralEntity

## Purpose

Abstract: basic data structure in the source code. A structural entity has a
declared type (`typing`) that points to the type of the variable.

## In Java

The variables of a Java program: fields, parameters, local variables, enum
constants, annotation type elements, `this` and `super`.

```java
class A {
    int f;                       // Attribute
    void m(int p) { int l; }     // Parameter p, LocalVariable l
}
@interface Ann { int value(); }  // AnnotationTypeAttribute
```

## Used by

[Attribute](../entities/Attribute.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md),
[EnumValue](../entities/EnumValue.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[LocalVariable](../entities/LocalVariable.md),
[Parameter](../entities/Parameter.md),
[UnknownVariable](../entities/UnknownVariable.md), through their own trait
([TAttribute](TAttribute.md), [TAnnotationTypeAttribute](TAnnotationTypeAttribute.md),
[TEnumValue](TEnumValue.md), [TImplicitVariable](TImplicitVariable.md),
[TLocalVariable](TLocalVariable.md), [TParameter](TParameter.md),
[TUnknownVariable](TUnknownVariable.md)).

## Properties

`TStructuralEntity` declares no property of its own. It extends:

- [TAccessible](TAccessible.md): `incomingAccesses`, `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](TTypedEntity.md): `typing`.
- [TNamedEntity](TNamedEntity.md): `name`.
- [TCanBeStub](TCanBeStub.md): `isStub` (which extends [TSourceEntity](TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`).
- `TEntityMetaLevelDependency` (external, properties unknown).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Open questions

None.
