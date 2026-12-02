# TInvocationsReceiver

## Purpose

Abstract: an entity that can receive invocations: the receiver of an
[Invocation](../entities/Invocation.md). Famix calls it a named entity
(variable, class...) receiving the invocation.

## In Java

The qualifier of a method invocation (JLS 15.12), and the implicit `this` or
`super`:

```java
void n(A other) {
    other.m();    // receiver: the Parameter other
    this.m();     // receiver: the ImplicitVariable this
    A.s();        // the qualifier A is a class
}
```

In FamixJava the receiver is one of the entities below; the type of `receiver`
in [TInvocation](TInvocation.md) is `TInvocationsReceiver`.

## Used by

[Variable](../entities/Variable.md) and its subclasses
[Attribute](../entities/Attribute.md), [Parameter](../entities/Parameter.md),
[LocalVariable](../entities/LocalVariable.md),
[EnumValue](../entities/EnumValue.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[UnknownVariable](../entities/UnknownVariable.md), [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md);
[Interface](../entities/Interface.md) and its subclass [ParametricInterface](../entities/ParametricInterface.md);
[Enum](../entities/Enum.md); through [TClass](TClass.md),
[Class](../entities/Class.md) and its subclasses
[Exception](../entities/Exception.md) and [ParametricClass](../entities/ParametricClass.md). Directly: `Enum`,
`Interface`, `Variable`.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| receivingInvocations | TInvocation | many | receiver | yes | | List of invocations performed on this entity (considered as the receiver). |

## Open questions

None.
