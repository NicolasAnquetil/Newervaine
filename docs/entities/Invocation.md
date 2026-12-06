# Invocation

## Purpose

The invocation of a message (signature) on a receiver by a behavioural entity.
It has a `sender`, the behavioural entity that sends the message; a `receiver`,
the entity (variable, class...) that receives it; and `candidates`, the list of
potential behavioural entities that are actually being invoked. For each
invocation in the source code, there is one invocation, even from the same
behavioural entity towards the same receiver and the same message.

## In Java

The method invocation expression (JLS 15.12) made in the body of a method.

```java
class A {
    void m() { }
    void n(A other) {
        m();          // invocation: sender n, signature m(), candidates include A.m
        other.m();    // invocation: sender n, receiver other (a Parameter), signature m()
    }
}
```

What the metamodel offers:

- The ends of an `Invocation` are the `sender`, a
  [TWithInvocations](../traits/TWithInvocations.md) ([Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md)),
  and the `candidates`, a collection of
  [TInvocable](../traits/TInvocable.md) (the methods).
- Candidates: Famix describes them as the potential behavioural entities that
  are actually being invoked, particularly useful for dynamic languages. Its
  example, in Smalltalk: `anObject aSelector.` gives one invocation from the
  current method to the variable `anObject` with the candidate `aSelector`; the
  candidates also contain all the methods defining a similar signature. In
  Java, a call to an overridable method can reach the method of any subclass
  (dynamic dispatch, JLS 15.12.4): `candidates` is a collection, so the
  metamodel can hold the declared method and its overriding methods.
  In FamixJava, `candidates` holds exactly one method (decision on #18):
  for `super.m()`, the method found by searching upward from the
  superclass; for any other call (static, private, constructor, `final` or
  overridable), the method the compiler resolves from the static type of
  the receiver. Overriding methods are not candidates.
- Receiver: a [TInvocationsReceiver](../traits/TInvocationsReceiver.md), that
  is a [Variable](Variable.md) (an attribute, parameter, local variable,
  implicit variable `this` or `super`...), a [Class](Class.md), an
  [Interface](Interface.md) or an [Enum](Enum.md). Famix: named entity
  (variable, class...) receiving the invocation. Famix has two tests on it:
  `isSelfInvocation` (the receiver is an implicit variable `self`; `this` in
  FamixJava) and `isSuperInvocation` (the receiver is an implicit variable
  `super`). The receiver is the one written in the source; it is not set
  for a call without explicit receiver (`work()`) nor for a constructor
  call (`new B()`) (decisions on #18).
- `signature` is a `String`, the signature of the message being sent
  (Famix). For FamixJava, a new `Invocation` has the signature `nosignature`
  until it is set. The invocation of a constructor (`new X()`) has the
  signature of that constructor, `X()` (decision on #18); `new X()` also
  gives a [Reference](Reference.md) to the class `X`. For an anonymous class,
  `new C(args) { }` invokes the constructor of `C` matching the arguments,
  and `new I() { }` (an interface) gives no Invocation (decision on #18). An implicit
  `super()` call (JLS 8.8.7), not written in the source, is not an
  Invocation (decision on #18). For the signature
  of a method, see
  [THasSignature](../traits/THasSignature.md).
- Class instance creation `new B()` (JLS 15.9): Famix says `new B()` is an
  invocation of the default constructor, and not a [Reference](Reference.md).
- Famix does not mention explicit constructor invocations `this(...)` and
  `super(...)` (JLS 8.8.7.1).
- A method reference `X::m` (JLS 15.13) is not a method invocation: see
  [Reference](Reference.md).
- Order of several invocations: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md). Famix's example: in
  `void a() { b(); c(); }` the invocation of `b` and the one of `c` are bound
  together.
- [ParametricInvocation](ParametricInvocation.md) is a subclass that adds [TParametricAssociation](../traits/TParametricAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TInvocation](../traits/TInvocation.md).
- Subclasses: [ParametricInvocation](ParametricInvocation.md).

## Properties

Properties `Invocation` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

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
