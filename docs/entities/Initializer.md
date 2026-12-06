# Initializer

## Purpose

An initialization block, or the definition of the attributes of a class.

## In Java

An initialization block or the definition of the attributes of a class: a
static initializer (JLS 8.7), an instance initializer (JLS 8.6), or the
initializers of the fields of a class (JLS 8.3.2):

```java
class A {
    static int s = compute();   // field initializer
    int x = 1;                  // field initializer
    static { s++; }             // static initializer: initialization block, isClassSide
    { x++; }                    // instance initializer: initialization block
}
```

- `isInitializationBlock` true: the Initializer is an initialization block;
  Famix defines the static one as an initialization block with `isClassSide`
  true and the instance one as an initialization block with `isClassSide`
  false.
- `isInitializationBlock` false: the Initializer represents the definition
  of the attributes of a class, that is, the field initializers. Such an
  Initializer is named `<Initializer>`.
- Famix gives `name` the default value `<Initializer>` on any Initializer;
  on a `Method`, `isInitializationBlock` is defined as the name being
  `<Initializer>`.
- An Initializer is a `Method` of its `parentType`: it can contain accesses,
  invocations, references, local variables, and declare or catch exceptions.
- `isInitializer` is true on Initializer, false on `Method`.
- Anchor (decision on #18): an initialization block is anchored on the
  block, from `static` (or `{`) to the closing `}`. The `<Initializer>` of
  the field initializers has no `sourceAnchor`: it is not a declaration of
  the source but regroups instructions of several field declarations.
- The `<Initializer>` of the field initializers (decisions on #18): a class
  has two at most, one for its static field initializers (`isClassSide`
  true) and one for its instance field initializers, each only when there is
  at least one such initializer. Its `signature` is `<Initializer>()`; it has
  no `visibility` and no `typing`. A field initializer writes its field:
  `int count = 0` is a write [Access](Access.md) to `count` from the
  `<Initializer>`.

## Hierarchy

- Superclass: [Method](Method.md).
- Traits: none of its own (all come from `Method`).
- Subclasses: none.

## Properties

Properties `Initializer` declares itself, from no trait:

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isConstructor | Boolean | one | | yes | | Is the method a constructor for its class? |
| isInitializationBlock | Boolean | one | | | | If true, the entity is an initialization block. If false, the entity represents the definition of the attributes of a class. |
| isInitializer | Boolean | one | | yes | | Derived; false on Method, true on Initializer. |

## Inherited properties

All the properties of [Method](Method.md), documented there, and so those of
its traits: `clientBehaviours`, `fanIn`, `fanOut`, `invokedMethods`,
`invokingMethods`, `isDead`, `isDefault`, `isImplementing`, `isJUnit4Test`,
`isOverridden`, `isOverriding`, `isRoot`, `numberOfAccesses`,
`numberOfConditionals`, `numberOfContainedEntities`, `numberOfDeadChildren`,
`numberOfExternalClients`, `numberOfExternalProviders`,
`numberOfInternalClients`, `numberOfInternalProviders`,
`numberOfInvokedMethods`, `providerBehaviours`.

From [TMethod](../traits/TMethod.md): `parentType`. From
[THasSignature](../traits/THasSignature.md): `signature`. From
[TInvocable](../traits/TInvocable.md): `incomingInvocations`. From
[TWithParameters](../traits/TWithParameters.md): `parameters`,
`numberOfParameters`. From
[TWithLocalVariables](../traits/TWithLocalVariables.md): `localVariables`.
From [TWithImplicitVariables](../traits/TWithImplicitVariables.md):
`implicitVariables`. From [TWithStatements](../traits/TWithStatements.md):
`numberOfStatements`; from [TWithAccesses](../traits/TWithAccesses.md):
`accesses`; from [TWithInvocations](../traits/TWithInvocations.md):
`outgoingInvocations`, `numberOfOutgoingInvocations`; from
[TWithReferences](../traits/TWithReferences.md): `outgoingReferences`; from
[TCanBeStub](../traits/TCanBeStub.md): `isStub`. From
[TWithExceptions](../traits/TWithExceptions.md): `thrownExceptions`,
`caughtExceptions`, `declaredExceptions`.

From [TMethodMetrics](../traits/TMethodMetrics.md): `cyclomaticComplexity`,
`hierarchyNestingLevel`, `numberOfAnnotationInstances`. From [TTypedEntity](../traits/TTypedEntity.md): `typing`.

From [TCanBeAbstract](../traits/TCanBeAbstract.md): `isAbstract`; from
[TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide`; from
[TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`; from
[TCanBeSynchronized](../traits/TCanBeSynchronized.md): `isSynchronized`;
from [THasKind](../traits/THasKind.md): `kind`, `isConstant`, `isGetter`,
`isSetter`; from [THasVisibility](../traits/THasVisibility.md): `visibility`,
`isPublic`, `isPrivate`, `isProtected`, `isPackageVisibility`; from
[TImportable](../traits/TImportable.md): `incomingImports`; from
[TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`; from [TNamedEntity](../traits/TNamedEntity.md): `name`;
from [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`.

From [ContainerEntity](ContainerEntity.md): `types`, `numberOfClasses`,
`definedAnnotationTypes`. From [NamedEntity](NamedEntity.md):
`annotationInstances`. From [SourcedEntity](SourcedEntity.md):
`numberOfJavaNullChecks`.

## Open questions

None.
