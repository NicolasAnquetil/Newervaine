# UnknownVariable

## Purpose

A Java variable that is not known.

## In Java

No Java construct is named for it. The metamodel offers:

- the properties of a [TStructuralEntity](../traits/TStructuralEntity.md)
  only: `name`, `typing`, `incomingAccesses`, `isStub`, source anchor;
- no container: unlike the other variables, `UnknownVariable` has no
  `parent...` property, so it is not owned by a type, an enum or a behaviour;
- no comments and no modifiers.

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TUnknownVariable](../traits/TUnknownVariable.md).
- Subclasses: none.

## Properties

Properties `UnknownVariable` declares itself, from no trait (10):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

## Inherited properties

From [TUnknownVariable](../traits/TUnknownVariable.md): none of its own.

From [TStructuralEntity](../traits/TStructuralEntity.md), through its super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`, opposite `candidates`), and derived `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from [TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
