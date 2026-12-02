# ParametricInvocation

## Purpose

A Java invocation association that is linked to concretizations: an
[Invocation](Invocation.md) that is also a
[TParametricAssociation](../traits/TParametricAssociation.md) (Famix: an
association that is linked to a parameter concretization).

## In Java

A method invocation (JLS 15.12) of a generic method (JLS 8.4.4) or of a method of a generic class, possibly with explicit type arguments (JLS 15.12).

```java
class A {
    static <T> T id(T x) { return x; }
    void n() {
        A.<String>id("a");   // Invocation from n; the candidate is the generic method id
    }
}
```

What the metamodel offers:

- `ParametricInvocation` is an [Invocation](Invocation.md) (same ends, see its page) that adds the
  property `concretizations` of
  [TParametricAssociation](../traits/TParametricAssociation.md): the
  [Concretization](Concretization.md) associations it triggers
  (`triggeringAssociation` is the opposite).
- Famix: a [Concretization](Concretization.md) is always triggered by another
  association whose target is a parametric entity
  ([TParametricEntity](../traits/TParametricEntity.md)); the type parameter of
  that entity is the target of the concretization, the type argument its
  source.
- The `candidates` of an `Invocation` are [TInvocable](../traits/TInvocable.md) methods; a [ParametricMethod](ParametricMethod.md) is a [Method](Method.md), so it can be one.
- The metamodel has no other property on `ParametricInvocation` for the type arguments:
  they are reached through `concretizations` and, on each
  [Concretization](Concretization.md), `typeArgument`.

## Hierarchy

- Superclass: [Invocation](Invocation.md).
- Traits: [TParametricAssociation](../traits/TParametricAssociation.md).
- Subclasses: none.

## Properties

Properties `ParametricInvocation` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TParametricAssociation](../traits/TParametricAssociation.md):
`concretizations` (many [TConcretization](../traits/TConcretization.md),
opposite `triggeringAssociation`, derived: the parameter concretizations
associated with this association).

From [TInvocation](../traits/TInvocation.md): `candidates` (many
[TInvocable](../traits/TInvocable.md), opposite `incomingInvocations`: the
candidate behaviours), `receiver` (one
[TInvocationsReceiver](../traits/TInvocationsReceiver.md), opposite
`receivingInvocations`), `sender` (one
[TWithInvocations](../traits/TWithInvocations.md), opposite
`outgoingInvocations`).

From [THasSignature](../traits/THasSignature.md): `signature`.

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
