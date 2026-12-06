# PrimitiveType

## Purpose

A Java primitive type.

## In Java

The primitive types (JLS 4.2): `byte`, `short`, `int`, `long`, `char`
(integral), `float`, `double` (floating-point) and `boolean`.

```java
int count;                 // a variable typed by the PrimitiveType int
```

- `void` (JLS 8.4.5) is a method result, not a type. `Method` and `Initializer` test `declaredType name = 'void'` (`FamixJavaMethod`, `FamixJavaInitializer`), so `void` is a type named `void`; no source names its entity class.
- The metamodel has no array entity (JLS 10) nor a property for array
  types or dimensions.
- `PrimitiveType` has `typeContainer` (from `TType`) but no `parentPackage`.
  A primitive type has no container: `typeContainer` is not set (decision
  on #18).
- A primitive type is a stub (`isStub` true): it is used but never declared
  in the analysed source. `void` is a PrimitiveType named `void` (decisions
  on #18).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TPrimitiveType](../traits/TPrimitiveType.md), [TTypeArgument](../traits/TTypeArgument.md).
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
from [TReferenceable](../traits/TReferenceable.md) `incomingReferences`; from [TBound](../traits/TBound.md)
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

From [TWithMethods](../traits/TWithMethods.md): `methods`,
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount`.

From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations` (many
[TConcretization](../traits/TConcretization.md), opposite `typeArgument`, derived).

## Open questions

None.
