# ParametricMethod

## Purpose

A Java method that declares type parameters: a parametric entity (Famix: a
type with parameters), the [TParametricEntity](../traits/TParametricEntity.md)
trait on a [Method](Method.md).

## In Java

A generic method declaration (JLS 8.4.4). A generic constructor (JLS 8.8.4) is a constructor with type parameters; Famix's `isConstructor` is a property of every `Method`, so `ParametricMethod` has it too.

```java
class A {
    <T> T id(T x) { return x; }                    // ParametricMethod id, TypeParameter T
    <T extends Comparable<T>> A(T seed) { }        // generic constructor (JLS 8.8.4)
}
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
- Type parameters of the class and of the method are declared separately in
  Java: the type parameters of a generic method belong to the method
  (`genericEntity`), those of the enclosing generic class to the class.

## Hierarchy

- Superclass: [Method](Method.md).
- Traits: [TParametricEntity](../traits/TParametricEntity.md).
- Subclasses: none.

## Properties

Properties `ParametricMethod` declares itself, with no trait: none. Its only
property of its own, `typeParameters`, comes from a trait (the class
redeclares it).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricEntity](../traits/TParametricEntity.md): `typeParameters`
(many [TTypeParameter](../traits/TTypeParameter.md), opposite
`genericEntity`, derived: the type parameters of this parametric entity).

From [Method](Method.md): the properties `Method` declares
(`clientBehaviours`, `fanIn`, `fanOut`, `invokedMethods`, `invokingMethods`,
`isConstructor`, `isDead`, `isDefault`, `isImplementing`, `isInitializer`,
`isJUnit4Test`, `isOverridden`, `isOverriding`, `isRoot`, `numberOfAccesses`,
`numberOfConditionals`, `numberOfContainedEntities`, `numberOfDeadChildren`,
`numberOfExternalClients`, `numberOfExternalProviders`,
`numberOfInternalClients`, `numberOfInternalProviders`,
`numberOfInvokedMethods`, `providerBehaviours`) and those it inherits (see
its page): `parentType`; `signature`; `incomingInvocations`; `parameters`,
`numberOfParameters`; `localVariables`; `implicitVariables`;
`numberOfStatements`, `accesses`, `outgoingInvocations`,
`numberOfOutgoingInvocations`, `outgoingReferences`, `isStub`;
`thrownExceptions`, `caughtExceptions`, `declaredExceptions`;
`cyclomaticComplexity`, `hierarchyNestingLevel`,
`numberOfAnnotationInstances`; `typing`; `isAbstract`, `isClassSide`,
`isFinal`, `isSynchronized`; `kind`, `isConstant`, `isGetter`, `isSetter`;
`visibility`, `isPublic`, `isPrivate`, `isProtected`, `isPackageVisibility`;
`incomingImports`; `comments`, `hasComments`, `numberOfComments`; `name`;
`sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`; `types`,
`numberOfClasses`, `definedAnnotationTypes`; `annotationInstances`;
`numberOfJavaNullChecks`.

## Open questions

None.
