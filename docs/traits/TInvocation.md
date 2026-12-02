# TInvocation

## Purpose

The invocation of a message (signature) on a receiver by a behavioural entity.
It has a `sender`, the behavioural entity that sends the message; a `receiver`,
the entity that receives it; and `candidates`, the list of potential
behavioural entities that are actually being invoked (particularly useful for
dynamic languages). In an invocation, the source (Famix: from) is the sender
and the target (to) is the list of candidates. For each invocation in the
source code, there is one invocation, even from the same behavioural entity
towards the same receiver and the same message.

## In Java

The method invocation expressions (JLS 15.12) of a method body, see
[Invocation](../entities/Invocation.md). Famix says that `new B()` (JLS 15.9)
is an invocation of the default constructor.

```java
void n(A other) { other.m(); }   // sender n, receiver other, signature m(), candidates: A.m and its overriding methods
```

Famix reads the target of an invocation as one `invokedEntity` when there is
exactly one candidate, and fails otherwise.

## Used by

[Invocation](../entities/Invocation.md) and its subclass [ParametricInvocation](../entities/ParametricInvocation.md).

Extends [TAssociation](TAssociation.md) and
[THasSignature](THasSignature.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| candidates | TInvocable | many | incomingInvocations | | | List of candidate behavioural entities for receiving the invocation. To-side of the association. |
| receiver | TInvocationsReceiver | one | receivingInvocations | | | Named entity (variable, class...) receiving the invocation. To-side of the association. |
| sender | TWithInvocations | one | outgoingInvocations | | | Behavioural entity making the call. From-side of the association. |

`signature` comes from [THasSignature](THasSignature.md).

## Open questions

None.
