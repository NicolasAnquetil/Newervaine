# Reference

## Purpose

A reference is created whenever an entity is manipulated as a variable. For
example, when a class is passed as a parameter to a method, when a static
method is invoked on a class, or when a method is referenced as a method and
not as a method invocation. A reference goes from a `referencer` to a
`referredEntity`.

## In Java

Famix's example, in Java:

```java
void a() {
    B bObject = new B();   // not a Reference: B is the type of bObject; new B() is an invocation
    B.aStaticMethod();     // the one Reference: from a to the class B
}
```

Famix: the declaration of `bObject` makes `B` the type of a variable, not a
`Reference`, and `new B()` is an invocation of the default constructor, not a
`Reference` (see [Invocation](Invocation.md)).

What the metamodel offers:

- The ends of a `Reference` are the `referencer`, a
  [TWithReferences](../traits/TWithReferences.md) ([Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md)),
  and the `referredEntity`, a
  [TReferenceable](../traits/TReferenceable.md): a type ([Class](Class.md),
  [Interface](Interface.md), [Enum](Enum.md), [Exception](Exception.md),
  [PrimitiveType](PrimitiveType.md), [AnnotationType](AnnotationType.md), [TypeParameter](TypeParameter.md),
  [Wildcard](Wildcard.md), [ParametricClass](ParametricClass.md), [ParametricInterface](ParametricInterface.md)). A [Method](Method.md)
  and an [Attribute](Attribute.md) are not `TReferenceable`.
- What Famix says references are: the entity manipulated as a variable (the
  three cases above).
- An instance creation `new X()` gives a Reference to the class `X`, besides
  the [Invocation](Invocation.md) of its constructor (decision on #18). For an
  anonymous class (`new Runnable() { }`), the Reference is to the supertype
  written after `new`, `Runnable` (decision on #18).
- Method references `X::m` (JLS 15.13): Famix says a method referenced as a
  method and not as a method invocation gives a reference, and that in Java we
  can reference methods; but no `Method` is `TReferenceable` in FamixJava: a
  `Method` cannot be the `referredEntity` of a `Reference`.
- Famix also says that `Reference` used to be defined between two container
  entities, to represent dependencies between containers computed from the
  dependencies of the contained entities (for example between two packages).
  In the metamodel, the `referencer` is a `TWithReferences` and the
  `Package` is not one.
- Order of several references: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md).
- [ParametricReference](ParametricReference.md) is a subclass that adds [TParametricAssociation](../traits/TParametricAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TReference](../traits/TReference.md).
- Subclasses: [ParametricReference](ParametricReference.md).

## Properties

Properties `Reference` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TReference](../traits/TReference.md): `referencer` (one
[TWithReferences](../traits/TWithReferences.md), opposite
`outgoingReferences`: the source entity making the reference),
`referredEntity` (one [TReferenceable](../traits/TReferenceable.md), opposite
`incomingReferences`: the target entity referenced).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
