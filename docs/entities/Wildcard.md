# Wildcard

## Purpose

A Java wildcard: a bounded wildcard, lower bounded with the keyword `super` or
upper bounded with the keyword `extends`. It is a [Type](Type.md) that can be
used as a type argument.

## In Java

A wildcard type argument (JLS 4.5.1).

```java
List<?> a;                   // unbounded wildcard
List<? extends Number> b;    // upper bounded wildcard
List<? super Integer> c;     // lower bounded wildcard
```

What the metamodel offers:

- `upperBound` (Famix: upper bound on wildcard, specified by the `extends`
  keyword) and `lowerBound` (lower bound, specified by the `super` keyword)
  are each one [TBound](../traits/TBound.md); `TBound` is a trait of
  [Type](Type.md), so any type can be the bound. Their opposites on the
  bound are `upperBoundedWildcards` and `lowerBoundedWildcards`.
- Being `one`, each bound holds a single type. The metamodel has no property
  that marks a wildcard as unbounded (`?`).
- A `Wildcard` is a [TTypeArgument](../traits/TTypeArgument.md): it can be the
  source of a [Concretization](Concretization.md) (`outgoingConcretizations`).
  It is not a [TTypeParameter](../traits/TTypeParameter.md).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TBounded](../traits/TBounded.md),
  [TTypeArgument](../traits/TTypeArgument.md).
- Subclasses: none.

## Properties

Properties `Wildcard` declares itself, with no trait: none. All of its
properties come from [Type](Type.md) or traits.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TBounded](../traits/TBounded.md): `upperBound`, `lowerBound` (one
[TBound](../traits/TBound.md), opposites `upperBoundedWildcards`,
`lowerBoundedWildcards`).

From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations`
(many [TConcretization](../traits/TConcretization.md), opposite
`typeArgument`, derived).

From [Type](Type.md): the properties of `Type` (see its page): `isInnerClass`,
`fanIn`, `fanOut`, `isDead`, `isRoot`, `numberOfContainedEntities`,
`numberOfDeadChildren`, `numberOfExternalClients`,
`numberOfExternalProviders`, `numberOfInternalClients`,
`numberOfInternalProviders`; from [TType](../traits/TType.md): `typeContainer`,
`incomingTypings`; from [TReferenceable](../traits/TReferenceable.md):
`incomingReferences`; from [TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md): `name`, `isStub`; from
[TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`; from [TBound](../traits/TBound.md): `lowerBoundedWildcards`,
`upperBoundedWildcards`; from [TWithMethods](../traits/TWithMethods.md):
`methods`, `numberOfAbstractMethods`, `numberOfMethods`,
`tightClassCohesion`, `weightedMethodCount`; from
[ContainerEntity](ContainerEntity.md): `types`, `numberOfClasses`,
`definedAnnotationTypes`; from [NamedEntity](NamedEntity.md):
`annotationInstances`, `numberOfAnnotationInstances`; from
[SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks`.

## Open questions

None.
