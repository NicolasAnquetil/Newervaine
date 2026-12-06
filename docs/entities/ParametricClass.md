# ParametricClass

## Purpose

A Java class that declares type parameters: a parametric entity (Famix: a
type with parameters), the [TParametricEntity](../traits/TParametricEntity.md)
trait on a [Class](Class.md).

## In Java

A generic class declaration (JLS 8.1.2).

```java
class Box<T> { }                       // ParametricClass Box, TypeParameter T
class Pair<K, V extends Number> { }   // two type parameters, V bounded
```

What the metamodel offers:

- Famix's deprecated methods on [TParametricEntity](../traits/TParametricEntity.md)
  say that parameterized (that is, concrete) entities are not represented
  anymore and that a parametric entity is always generic; `usesGenerics` adds
  that it has at least one type parameter. `typeParameters` (derived; opposite
  `genericEntity`) holds its [TypeParameter](TypeParameter.md) entities.
  Famix: they can be any type except primitive types.
- Famix: a [Concretization](Concretization.md) is triggered by an association
  whose target is a parametric entity (see
  [TParametricAssociation](../traits/TParametricAssociation.md)). A use of a
  parameterized type is not an entity: it is a parametric association to
  this generic entity, carrying one concretization per type parameter (see
  [Concretization](Concretization.md)).
- The metamodel has no entity or property for raw types (JLS 4.8).

## Hierarchy

- Superclass: [Class](Class.md).
- Traits: [TParametricEntity](../traits/TParametricEntity.md).
- Subclasses: none.

## Properties

Properties `ParametricClass` declares itself, with no trait: none. Its only
property of its own, `typeParameters`, comes from a trait (the class
redeclares it).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricEntity](../traits/TParametricEntity.md): `typeParameters`
(many [TTypeParameter](../traits/TTypeParameter.md), opposite
`genericEntity`, derived: the type parameters of this parametric entity).

From [Class](Class.md): the properties `Class` declares (`isJUnit4TestCase`,
`fanIn`, `fanOut`, `isDead`, `isRoot`, `numberOfContainedEntities`,
`numberOfDeadChildren`, `numberOfExternalClients`,
`numberOfExternalProviders`, `numberOfInternalClients`,
`numberOfInternalProviders`) and those it inherits (see its page):
`isTestCase`, `weightOfAClass`; `isAbstract`, `isClassSide`, `isFinal`;
`visibility`, `isPublic`, `isPrivate`, `isProtected`, `isPackageVisibility`;
`parentPackage`; `imports`, `incomingImports`; `interfaceImplementations`;
`outgoingConcretizations`; `lcom2`, `lcom3`; `numberOfAccessorMethods`,
`numberOfConstructorMethods`, `numberOfPrivateMethods`,
`numberOfProtectedMethods`, `numberOfPublicMethods`; `attributes`,
`numberOfAttributes`; `superInheritances`, `subInheritances`,
`hierarchyNestingLevel`, `numberOfDirectSubclasses`, `numberOfSubclasses`,
`subclassHierarchyDepth`; `methods`, `numberOfAbstractMethods`,
`numberOfMethods`, `tightClassCohesion`, `weightedMethodCount`; `comments`,
`hasComments`, `numberOfComments`; `receivingInvocations`; `isInnerClass`,
`typeContainer`, `incomingTypings`, `incomingReferences`,
`lowerBoundedWildcards`, `upperBoundedWildcards`, `name`, `isStub`,
`sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`, `types`,
`numberOfClasses`, `definedAnnotationTypes`, `annotationInstances`,
`numberOfAnnotationInstances`, `numberOfJavaNullChecks`.

## Open questions

None.
