# Parameter

## Purpose

One parameter in a behavioural declaration (method, lambda...).

## In Java

A formal parameter (JLS 8.4.1, 8.8.1).

```java
int addNumbers(final int a, String... rest) {   // two parameters: a (final, typing int), rest
    return a;
}
```

What the metamodel offers:

- A `Parameter` has a `name`, a `typing` (the declared type), `isFinal`,
  `comments` and `annotationInstances`. It has no property for variable
  arity (`String...`), nor for the position in the parameter list.
- Its container is `parentBehaviouralEntity`, a
  [TWithParameters](../traits/TWithParameters.md); the entities implementing
  it are [Method](Method.md), [Initializer](Initializer.md) and
  [ParametricMethod](ParametricMethod.md).
- Famix says a parameter belongs to a behavioural
  declaration (method, lambda...), but no FamixJava entity represents a
  lambda (the Famix traits `TLambda` and `TWithLambdas` are not used), so the
  only containers a `Parameter` can have are those methods.
- Catch parameters (JLS 14.20) and lambda parameters (JLS 15.27.1): the
  metamodel says nothing about them: no entity for a catch clause, and no
  property marking a `Parameter` or a [LocalVariable](LocalVariable.md) as one.
  `caughtExceptions` of [TWithExceptions](../traits/TWithExceptions.md) lists
  types, not variables. A catch parameter is a
  [LocalVariable](LocalVariable.md), not a Parameter (decision on #18).
  So is a lambda parameter, a LocalVariable of the enclosing method
  (decision on #18).
- Not a `Parameter`: the type parameters of a generic class or method
  ([TypeParameter](TypeParameter.md), a type).

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TCanBeFinal](../traits/TCanBeFinal.md), [TParameter](../traits/TParameter.md), [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `Parameter` declares itself, from no trait (10):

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

From [TParameter](../traits/TParameter.md): `parentBehaviouralEntity` (one `TWithParameters`, container, opposite `parameters`: the behaviour declaring the parameter).

From [TStructuralEntity](../traits/TStructuralEntity.md), through its super-traits:

- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `TAccess`, opposite `candidates`), and derived `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite `typedEntity`: the association to the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`, `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`.

From [TWithComments](../traits/TWithComments.md): `comments` (many `TComment`, opposite `commentedEntity`, derived), `hasComments`, `numberOfComments`.

From [Variable](Variable.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`, derived), from [TInvocationsReceiver](../traits/TInvocationsReceiver.md).

From [NamedEntity](NamedEntity.md): `annotationInstances` and `numberOfAnnotationInstances`, from [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md). From [SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived).

## Open questions

None.
