# TAccessible

## Purpose

Abstract: a structural entity that can be the target of accesses.

## In Java

A variable read or written by a method, see [Access](../entities/Access.md).

```java
class A {
    int f;
    void m() { f = f + 1; }   // two accesses to f, one write and one read
}
```

## Used by

Through [TStructuralEntity](TStructuralEntity.md): [Attribute](../entities/Attribute.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md),
[EnumValue](../entities/EnumValue.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[LocalVariable](../entities/LocalVariable.md),
[Parameter](../entities/Parameter.md),
[UnknownVariable](../entities/UnknownVariable.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| incomingAccesses | TAccess | many | candidates | | | All accesses pointing to this structural entity. |
| accessors | TWithAccesses | many | | yes | | The entities accessing this one: the accessor of each incoming access. |
| numberOfAccesses | Number | one | | yes | | The number of accesses to the entity. |
| numberOfAccessingClasses | Number | one | | yes | | The number of classes from which at least one method accesses the entity. |
| numberOfAccessingMethods | Number | one | | yes | | The number of methods accessing the entity. |
| numberOfGlobalAccesses | Number | one | | yes | | The number of accesses to the entity from outside the class defining it. |
| numberOfLocalAccesses | Number | one | | yes | | The number of accesses to the entity from inside the class defining it. |

## Open questions

None.
