# Enum

## Purpose

Models an enum, a type with a fixed set of values (`EnumValue`).

## In Java

An enum declaration (JLS 8.9); the constants are enum constants (JLS 8.9.1).

```java
public enum Day {
    SUNDAY, MONDAY, TUESDAY, WEDNESDAY,
    THURSDAY, FRIDAY, SATURDAY       // seven EnumValues
}
```

- The metamodel offers `enumValues` (many `TEnumValue`, opposite
  `parentEnum`, through `TWithEnumValues`, page pending, #32) for the
  constants, `attributes` and `methods` for its fields and methods, and
  inheritance relationships through `TWithInheritances`.
- The metamodel has no `TCanBeAbstract`, `TCanBeFinal`, `TCanBeClassSide` nor
  `TCanImplement` on `Enum`: `isAbstract`, `isFinal`, `isClassSide` and
  `interfaceImplementations` do not exist for an enum. `Enum` has no
  `parentPackage`; its container is `typeContainer`.
- A nested enum is implicitly static (JLS 8.9); `isInnerClass` follows the
  container like for any `Type`.
- A constant with a class body (JLS 8.9.1) is an anonymous class; see
  [Class](Class.md).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TEnum](../traits/TEnum.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImportable](../traits/TImportable.md),
  [TWithComments](../traits/TWithComments.md),
  [TWithImports](../traits/TWithImports.md),
  `TWithAttributes`, `TWithInheritances`, `TWithMethods` (pages pending,
  #32), `TInvocationsReceiver`, `TTypeArgument` (pages pending).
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
`TWithEnumValues` (page pending, #32): `enumValues`.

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

From [THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TImportable](../traits/TImportable.md): `incomingImports` (many
[TImport](../traits/TImport.md), opposite `importedEntity`, derived); from
[TWithImports](../traits/TWithImports.md): `imports` (many `TImport`,
opposite `importingEntity`, derived).

From [TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`.

From `TWithAttributes`, `TWithInheritances`, `TWithMethods` (pages pending,
#32): `attributes`, `numberOfAttributes`; `superInheritances`,
`subInheritances`, `hierarchyNestingLevel`, `numberOfDirectSubclasses`,
`numberOfSubclasses`, `subclassHierarchyDepth`; `methods`,
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount`.

From `TInvocationsReceiver` (page pending): `receivingInvocations` (many
`TInvocation`, opposite `receiver`, derived). From `TTypeArgument` (page
pending): `outgoingConcretizations` (many `TConcretization`, opposite
`typeArgument`, derived).

## Open questions

None.
