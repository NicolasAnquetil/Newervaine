# ImplicitVariable

## Purpose

A variable defined by the compiler in a context, such as `this` or `super`.

## In Java

The variables `this` (JLS 15.8.3) and `super` (JLS 15.11.2), which a method
uses without declaring them.

```java
class B extends A {
    int get() { return this.x + super.x; }   // uses the implicit variables this and super
}
```

What Famix says about them:

- Famix lists `self`, `super` and `thisContext` as examples of implicit
  variables.
- The Famix method `declaredType` answers the `typing`'s declared type when
  there is one; otherwise, for `self`, the enclosing class and, for `super`,
  the superclass of the enclosing class.
- The Famix method `isSuper` is true when the `name` is `super`; for
  FamixJava, `isSelf` is true when the `name` is `this`.
- The moose name is the moose name of the parent behaviour, `.`, then the
  `name` (`mooseNameOn:` of `FamixJavaImplicitVariable`).
- The container is `parentBehaviouralEntity`, a
  [TWithImplicitVariables](../traits/TWithImplicitVariables.md): [Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md).
  The metamodel has no property marking an `ImplicitVariable` as `this`
  rather than `super`, apart from the `name` tested by `isSelf` and `isSuper`.

When they exist (decision on #18): a method has an `ImplicitVariable` `this`
(or `super`) only when `this` (or `super`) is written in its body, and each
use of the keyword is an [Access](Access.md) to it. In `this.x`, there is an
Access to `this` and an Access to `x`. Like other entities, its
`sourceAnchor` records the place in the code where it appears: the first
occurrence of the keyword in the method.

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TImplicitVariable](../traits/TImplicitVariable.md).
- Subclasses: none.

## Properties

Properties `ImplicitVariable` declares itself, from no trait (10):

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

From [TImplicitVariable](../traits/TImplicitVariable.md): `parentBehaviouralEntity` (one `TWithImplicitVariables`, container, opposite `implicitVariables`: the behaviour using the variable).

From [TStructuralEntity](../traits/TStructuralEntity.md), through its super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`, opposite `candidates`), and derived `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from [TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
