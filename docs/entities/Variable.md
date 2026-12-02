# Variable

## Purpose

Abstract: A Java variable.

## In Java

A named element of a Java program that holds a value. Each kind of variable
has its own entity:

| Java element | Entity |
|---|---|
| field (JLS 8.3) | [Attribute](Attribute.md) |
| formal parameter (JLS 8.4.1, 8.8.1) | [Parameter](Parameter.md) |
| local variable (JLS 14.4) | [LocalVariable](LocalVariable.md) |
| enum constant (JLS 8.9.1) | [EnumValue](EnumValue.md) |
| `this`, `super` | [ImplicitVariable](ImplicitVariable.md) |
| variable that is not known | [UnknownVariable](UnknownVariable.md) |
| annotation type element (JLS 9.6.1) | [AnnotationTypeAttribute](AnnotationTypeAttribute.md) |

## Hierarchy

- Superclass: [NamedEntity](NamedEntity.md).
- Traits: [TInvocationsReceiver](../traits/TInvocationsReceiver.md).
- Subclasses: [Attribute](Attribute.md),
  [AnnotationTypeAttribute](AnnotationTypeAttribute.md),
  [EnumValue](EnumValue.md), [ImplicitVariable](ImplicitVariable.md),
  [LocalVariable](LocalVariable.md), [Parameter](Parameter.md),
  [UnknownVariable](UnknownVariable.md).

## Properties

`Variable` declares no property of its own.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TInvocationsReceiver](../traits/TInvocationsReceiver.md): `receivingInvocations` (many
`TInvocation`, opposite `receiver`, derived: the invocations performed on
this entity, considered as their receiver).

From [NamedEntity](NamedEntity.md): the derived metrics `fanIn`, `fanOut`,
`isDead`, `isRoot`, `numberOfContainedEntities`, `numberOfDeadChildren`,
`numberOfExternalClients`, `numberOfExternalProviders`,
`numberOfInternalClients`, `numberOfInternalProviders`;
[TNamedEntity](../traits/TNamedEntity.md): `name`;
[TWithAnnotationInstances](../traits/TWithAnnotationInstances.md):
`annotationInstances`, `numberOfAnnotationInstances`;
[TSourceEntity](../traits/TSourceEntity.md) (through
[SourcedEntity](SourcedEntity.md)): `sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`; `SourcedEntity`:
`numberOfJavaNullChecks`.

## Open questions

None.
