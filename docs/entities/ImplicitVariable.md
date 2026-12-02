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

- Famix names `self`, `super` and `thisContext` as examples of implicit
  variables (the first and last are Smalltalk names).
- The Famix method `declaredType` answers the `typing`'s declared type when
  there is one; otherwise, for `self`, the enclosing class and, for `super`,
  the superclass of the enclosing class.
- The Famix method `isSuper` is true when the `name` is `super`; `isSelf` is
  left unimplemented.
- The container is `parentBehaviouralEntity`, a
  [TWithImplicitVariables](../traits/TWithImplicitVariables.md): [Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md).
  The metamodel has no property marking an `ImplicitVariable` as `this`
  rather than `super`, apart from the `name`.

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
- `TTypedEntity` (page pending): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from `TInvocationsReceiver` (page pending).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

What is the `name` of the `ImplicitVariable` standing for `this`? Famix `isSuper` tests the name `super`, `isSelf` is not implemented, and the examples Famix gives are `self` and `thisContext`.
