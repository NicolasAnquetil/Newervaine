# PrimitiveType

## Purpose

A primitive type of the language.

## In Java

The primitive types (JLS 4.2): `byte`, `short`, `int`, `long`, `char`
(integral), `float`, `double` (floating-point) and `boolean`.

```java
int count;                 // a variable typed by the PrimitiveType int
```

- `void` (JLS 8.4.5) is a method result, not a type. The sources do
  not say which entity stands for it; Famix tests the declared type of a
  method with `declaredType name = 'void'` (see Open questions).
- The metamodel has no array entity (JLS 10) nor a property for array
  types or dimensions.
- `PrimitiveType` has `typeContainer` (from `TType`) but no `parentPackage`.

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TPrimitiveType](../traits/TPrimitiveType.md), `TTypeArgument`
  (page pending).
- Subclasses: none.

## Properties

Properties `PrimitiveType` declares itself (all derived):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| containsReplicas | Boolean | one | | yes | | No Famix comment. |
| duplicationRate | Number | one | | yes | | No Famix comment. |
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
| replicas | Replica | one | | yes | | No Famix comment. |

## Inherited properties

From [TPrimitiveType](../traits/TPrimitiveType.md) (no property of its own):
the properties of [TType](../traits/TType.md).

From [Type](Type.md): `isInnerClass`, and what `Type` inherits: from
[TType](../traits/TType.md) `typeContainer` (container) and `incomingTypings`;
from `TReferenceable` `incomingReferences`; from `TBound`
`lowerBoundedWildcards`, `upperBoundedWildcards`; from
[TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md) `name`, `isStub`; from
[TSourceEntity](../traits/TSourceEntity.md) `sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`; from [ContainerEntity](ContainerEntity.md) `types`,
`numberOfClasses`, `definedAnnotationTypes`; from
[NamedEntity](NamedEntity.md) `annotationInstances`,
`numberOfAnnotationInstances`; from [SourcedEntity](SourcedEntity.md)
`numberOfJavaNullChecks`.

From `TWithMethods` (page pending, #32): `methods`,
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount`.

From `TTypeArgument` (page pending): `outgoingConcretizations` (many
`TConcretization`, opposite `typeArgument`, derived).

## Open questions

- Is `void` a `PrimitiveType`? No source says so; `Method` checks
  `declaredType name = 'void'` without naming the entity class.
