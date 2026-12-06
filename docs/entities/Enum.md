# Enum

## Purpose

Models an enum, with its values (`EnumValue`).

## In Java

An enum declaration (JLS 8.9); the constants are enum constants (JLS 8.9.1).

```java
public enum Day {
    SUNDAY, MONDAY, TUESDAY, WEDNESDAY,
    THURSDAY, FRIDAY, SATURDAY       // seven EnumValues
}
```

- The metamodel offers `enumValues` (many `TEnumValue`, opposite
  `parentEnum`, through [TWithEnumValues](../traits/TWithEnumValues.md)) for the
  constants, `attributes` and `methods` for its fields and methods, and
  inheritance relationships through [TWithInheritances](../traits/TWithInheritances.md).
- The metamodel has no `TCanBeAbstract`, `TCanBeFinal`, `TCanBeClassSide` nor
  [TCanImplement](../traits/TCanImplement.md) on `Enum`: `isAbstract`, `isFinal`, `isClassSide` and
  `interfaceImplementations` do not exist for an enum. `Enum` has no
  `parentPackage`; its container is `typeContainer`.
- A nested enum is implicitly static (JLS 8.9); `isInnerClass` follows the
  container like for any `Type`.
- A constant with a class body (JLS 8.9.1) is an anonymous class; see
  [Class](Class.md).
- An enum has an [Inheritance](Inheritance.md) to `java.lang.Enum`, its
  implicit superclass (JLS 8.9), like a class without `extends` has one to
  `Object` (decision on #18).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TEnum](../traits/TEnum.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImportable](../traits/TImportable.md),
  [TWithComments](../traits/TWithComments.md),
  [TWithImports](../traits/TWithImports.md),
  [TWithAttributes](../traits/TWithAttributes.md), [TWithInheritances](../traits/TWithInheritances.md), [TWithMethods](../traits/TWithMethods.md), [TInvocationsReceiver](../traits/TInvocationsReceiver.md), [TTypeArgument](../traits/TTypeArgument.md).
- Subclasses: none.

## Properties

Properties `Enum` declares itself (all derived metrics):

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

From [TEnum](../traits/TEnum.md) (no property of its own) through
[TWithEnumValues](../traits/TWithEnumValues.md): `enumValues`.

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

From [THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TImportable](../traits/TImportable.md): `incomingImports` (many
[TImport](../traits/TImport.md), opposite `importedEntity`, derived); from
[TWithImports](../traits/TWithImports.md): `imports` (many `TImport`,
opposite `importingEntity`, derived).

From [TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`.

From [TWithAttributes](../traits/TWithAttributes.md), [TWithInheritances](../traits/TWithInheritances.md), [TWithMethods](../traits/TWithMethods.md): `attributes`, `numberOfAttributes`; `superInheritances`,
`subInheritances`, `hierarchyNestingLevel`, `numberOfDirectSubclasses`,
`numberOfSubclasses`, `subclassHierarchyDepth`; `methods`,
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount`.

From [TInvocationsReceiver](../traits/TInvocationsReceiver.md): `receivingInvocations` (many
`TInvocation`, opposite `receiver`, derived). From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations` (many [TConcretization](../traits/TConcretization.md), opposite
`typeArgument`, derived).

## Open questions

None.
