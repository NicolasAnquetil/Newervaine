# TClass

## Purpose

Abstract: represents an entity which can build new instances. A `TClass` is a
[TType](TType.md), therefore it is involved in supertype / subtype
relationships and it holds attributes and methods. A class is typically
scoped in a package; nested or anonymous classes are modelled by setting the
container of the class to a class or to a method, respectively.

## In Java

A class (JLS 8.1). See [Class](../entities/Class.md) for top-level, nested,
inner, local and anonymous classes.

## Used by

Directly: [Class](../entities/Class.md). Via [TException](TException.md):
[Exception](../entities/Exception.md). Also [ParametricClass](../entities/ParametricClass.md) (through
`Class`).

Extends [TType](TType.md), [TInvocationsReceiver](TInvocationsReceiver.md), [TWithAttributes](TWithAttributes.md),
[TWithInheritances](TWithInheritances.md), [TWithMethods](TWithMethods.md) and
[TWithComments](TWithComments.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isTestCase | Boolean | one | | yes | | True if the class is considered a test: a class in its superclass hierarchy is named `TestCase` (Famix `inheritsFromTestCase`), or `isJUnit4TestCase`. |
| weightOfAClass | Number | one | | yes | | Weight of a class. |

## Open questions

None.
