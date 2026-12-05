# TypeParameter

## Purpose

A Java type parameter: the generic type parameter associated to a parametric
entity. It is a [Type](Type.md) that can be bounded, thrown and used as a
type argument.

## In Java

A type variable (JLS 4.4), introduced by the type parameter section of a
generic class (JLS 8.1.2), a generic interface (JLS 9.1.2), a generic method
(JLS 8.4.4) or a generic constructor (JLS 8.8.4).

```java
class Box<T> { }                              // T: type parameter of the ParametricClass Box
interface Source<S> { }                       // S: of the ParametricInterface Source
<E extends Number> void m(E e) { }            // E: of the ParametricMethod m; upper bound Number
<X extends Throwable> void n() throws X { }   // X is a TThrowable: it can be declared thrown
```

What the metamodel offers:

- `genericEntity` is the entity that declares the type parameter, a
  [TParametricEntity](../traits/TParametricEntity.md)
  ([ParametricClass](ParametricClass.md),
  [ParametricInterface](ParametricInterface.md) or
  [ParametricMethod](ParametricMethod.md)); its opposite is `typeParameters`.
  A constructor is a [Method](Method.md), so the same property is available
  for it through `ParametricMethod`.
- `concretizations` (derived): the known [Concretization](Concretization.md)
  associations whose target is this type parameter; opposite of
  `typeParameter`.
- Bounds, from [TBounded](../traits/TBounded.md): Famix describes
  `upperBound` as specified by the `extends` keyword and `lowerBound` by the
  `super` keyword. Each is one [TBound](../traits/TBound.md), a single
  type: the metamodel has no property for the additional bounds of an
  intersection `T extends A & B` (JLS 4.4). The Java language gives a type
  variable no lower bound (JLS 4.4), only wildcards (JLS 4.5.1) have one;
  `lowerBound` is nevertheless available since `TypeParameter` uses
  `TBounded`.
- A `TypeParameter` is also a type argument
  ([TTypeArgument](../traits/TTypeArgument.md)): `outgoingConcretizations`
  holds the concretizations where it is the type argument (a use such as
  `List<T>` inside the generic class).
- It is a [TThrowable](../traits/TThrowable.md), like [Exception](Exception.md).
- Its `typeContainer` is its `genericEntity`, and it is a stub (`isStub`)
  exactly when its generic entity is one: `T` of an analysed `Box<T>` is not
  a stub, `E` of a stub `List` is (decisions on #18).
- An unbounded type parameter (`<R>`) has `upperBound` `java.lang.Object`,
  its implicit bound (JLS 4.4; decision on #18).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TBounded](../traits/TBounded.md),
  [TThrowable](../traits/TThrowable.md),
  [TTypeArgument](../traits/TTypeArgument.md),
  [TTypeParameter](../traits/TTypeParameter.md).
- Subclasses: none.

## Properties

Properties `TypeParameter` declares itself, with no trait: none. All of its
properties come from [Type](Type.md) or traits.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TTypeParameter](../traits/TTypeParameter.md): `genericEntity` (one
[TParametricEntity](../traits/TParametricEntity.md), opposite `typeParameters`),
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `typeParameter`, derived).

From [TBounded](../traits/TBounded.md): `upperBound`, `lowerBound` (one
[TBound](../traits/TBound.md), opposites `upperBoundedWildcards`,
`lowerBoundedWildcards`).

From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations`
(many `TConcretization`, opposite `typeArgument`, derived).

From [TThrowable](../traits/TThrowable.md): `catchingEntities`,
`declaringEntities`, `throwingEntities` (many
[TWithExceptions](../traits/TWithExceptions.md), derived).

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
