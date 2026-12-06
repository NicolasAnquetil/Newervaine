# Implementation

## Purpose

A Java implementation association.

## In Java

The `implements` clause of a class (JLS 8.1.5).

```java
interface I { }
interface J { }
class A implements I, J { }   // two Implementations: A -> I and A -> J
```

What the metamodel offers:

- Famix defines the source of the association as the `implementingClass`
  ([TCanImplement](../traits/TCanImplement.md): a [Class](Class.md) or an
  [Exception](Exception.md)) and its target as the `interface`
  ([TImplementable](../traits/TImplementable.md): an
  [Interface](Interface.md) or an [AnnotationType](AnnotationType.md)).
- A class can implement several interfaces: `interfaceImplementations` is
  `many`.
- A Java enum may also have an `implements` clause (JLS 8.9); `Enum` does not
  use `TCanImplement`, so the metamodel has no end for it.
- The `extends` clause of an interface is not an `Implementation`: it is an
  [Inheritance](Inheritance.md).
- An anonymous class `new I() { }` has an Implementation to the interface
  `I` (decision on #18).
- [ParametricImplementation](ParametricImplementation.md) is a subclass that adds
  [TParametricAssociation](../traits/TParametricAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TImplementation](../traits/TImplementation.md).
- Subclasses: [ParametricImplementation](ParametricImplementation.md).

## Properties

Properties `Implementation` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TImplementation](../traits/TImplementation.md): `interface` (one
[TImplementable](../traits/TImplementable.md), opposite `implementations`: the
interface), `implementingClass` (one
[TCanImplement](../traits/TCanImplement.md), opposite
`interfaceImplementations`: the class).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
