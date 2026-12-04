# Interface

## Purpose

A Java interface.

## In Java

An interface declaration (JLS 9.1).

```java
package p;
public interface Shape {        // top-level interface
    double PI = 3.14;            // field: implicitly public static final (JLS 9.3)
    double area();               // method (JLS 9.4)
    interface Visitor { }        // member interface, implicitly static (JLS 9.1.1, 9.5)
}
```

- Annotation types (JLS 9.6, `@interface`) are the separate entity
  [AnnotationType](AnnotationType.md).
- The metamodel offers `parentPackage` (through `TPackageable`) and
  `typeContainer` for the container of an interface, `isFinal`,
  `isClassSide` (`static`) and `visibility` as modifiers. It has no
  `isAbstract` on `Interface`, nor anything for `sealed` / `permits`
  (JLS 9.1.1, 9.1.4).
- For an interface extending other interfaces (JLS 9.1.3) the metamodel offers the
  inheritance relationships of [TWithInheritances](../traits/TWithInheritances.md) (`superInheritances`);
  a class implementing it is linked through `implementations` ([TImplementable](../traits/TImplementable.md)).
- Famix's `Type` answers false to `isInterface` and `Interface` answers true
  (a method, not a property).
- A parameterized interface is [ParametricInterface](ParametricInterface.md) (separate entity).
- An interface that is used but not declared in the analysed code is a stub
  (`isStub`).
- Implicit modifiers are set as the language defines them (decision on
  #18): a method without visibility modifier has `visibility` `public`
  (JLS 9.4); a field is `public`, `isClassSide` and `isFinal` (JLS 9.3).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TCanBeClassSide](../traits/TCanBeClassSide.md),
  [TCanBeFinal](../traits/TCanBeFinal.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImportable](../traits/TImportable.md),
  [TPackageable](../traits/TPackageable.md),
  [TWithComments](../traits/TWithComments.md),
  [TWithImports](../traits/TWithImports.md),
  [TImplementable](../traits/TImplementable.md), [TWithAttributes](../traits/TWithAttributes.md), [TWithInheritances](../traits/TWithInheritances.md),
  [TWithMethods](../traits/TWithMethods.md), [TInvocationsReceiver](../traits/TInvocationsReceiver.md),
  [TTypeArgument](../traits/TTypeArgument.md).
- Subclasses: [ParametricInterface](ParametricInterface.md).

## Properties

Properties `Interface` declares itself, with no trait: none. All of its
properties come from [Type](Type.md) or traits.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [Type](Type.md): `isInnerClass`, the metric properties it redeclares
(`fanIn`, `fanOut`, `isDead`, `isRoot`, `numberOfContainedEntities`,
`numberOfDeadChildren`, `numberOfExternalClients`,
`numberOfExternalProviders`, `numberOfInternalClients`,
`numberOfInternalProviders`), and what `Type` inherits: from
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

From [TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide`; from
[TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`; from
[THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TPackageable](../traits/TPackageable.md): `parentPackage` (one
`TPackage`, container, opposite `childEntities`).

From [TImportable](../traits/TImportable.md): `incomingImports` (many
[TImport](../traits/TImport.md), opposite `importedEntity`, derived); from
[TWithImports](../traits/TWithImports.md): `imports` (many `TImport`,
opposite `importingEntity`, derived).

From [TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`.

From [TImplementable](../traits/TImplementable.md): `implementations` (many
`TImplementation`, opposite `interface`, derived: implementation
relationships).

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
