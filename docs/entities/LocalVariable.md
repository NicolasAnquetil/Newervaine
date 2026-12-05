# LocalVariable

## Purpose

A local variable in the scope of a behavioural entity.

## In Java

A local variable (JLS 14.4): declared in the body of a method, constructor
or initializer block.

```java
int sum(int[] xs) {
    final int zero = 0;            // LocalVariable, isFinal
    int total = zero;              // LocalVariable, typing int
    for (int x : xs) {             // x is a local variable (JLS 14.14.2)
        total += x;
    }
    var copy = xs;                 // local variable with an inferred type (JLS 14.4.1)
    return total;
}
```

What the metamodel offers:

- A `LocalVariable` has a `name`, a `typing`, `isFinal`, `comments` and
  `annotationInstances`.
- Its container is `parentBehaviouralEntity`, a
  [TWithLocalVariables](../traits/TWithLocalVariables.md): [Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md).
  The metamodel has no entity for a block, a loop or a lambda, so there is no
  finer container.
- `var` (JLS 14.4.1): `typing` is the only link to a type, and Famix calls it
  the association to the declared type. Nothing in the metamodel says whether
  the type was written in the source or inferred, and no property marks a
  declaration written with `var`.
- Catch parameters (JLS 14.20): no entity or property distinguishes them, see
  [Parameter](Parameter.md). A catch parameter is a LocalVariable of the
  enclosing method (decision on #18).

## Hierarchy

- Superclass: [Variable](Variable.md).
- Traits: [TCanBeFinal](../traits/TCanBeFinal.md), [TLocalVariable](../traits/TLocalVariable.md), [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `LocalVariable` declares itself, from no trait (10):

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

From [TLocalVariable](../traits/TLocalVariable.md): `parentBehaviouralEntity` (one `TWithLocalVariables`, container, opposite `localVariables`: the behaviour declaring the variable).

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
