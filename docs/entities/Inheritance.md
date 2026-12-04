# Inheritance

## Purpose

A Java inheritance association.

## In Java

The `extends` clause of a class (JLS 8.1.4) and the `extends` clause of an
interface (JLS 9.1.3).

```java
class A { }
class B extends A { }          // Inheritance: subclass B, superclass A
interface I { }
interface J { }
interface K extends I, J { }   // two Inheritances: K -> I and K -> J
```

What the metamodel offers:

- Famix defines the source of the association as the `subclass` and its target
  as the `superclass`. Both ends are a
  [TWithInheritances](../traits/TWithInheritances.md): a [Class](Class.md), an
  [Interface](Interface.md), an [Enum](Enum.md) or an [AnnotationType](AnnotationType.md).
- A class has at most one `extends` clause with one class (JLS 8.1.4), an
  interface can extend several interfaces (JLS 9.1.3). `superInheritances` of
  [TWithInheritances](../traits/TWithInheritances.md) is `many`.
- Implicit `extends Object`: in the JLS, a class declaration without an
  `extends` clause has `java.lang.Object` as direct superclass, except
  `Object` itself (JLS 8.1.4). An interface without `extends` clause has no
  direct superinterface (JLS 9.1.3). The direct superclass of an enum is
  `java.lang.Enum` (JLS 8.9). The metamodel has no property on `Inheritance`
  to tell an inheritance written in the source from one that is not.
- A class without `extends` clause has an Inheritance to `java.lang.Object`
  (decision on #18), its implicit superclass (JLS 8.1.4); `Object` is then
  a stub [Class](Class.md) if it is not in the analysed source. This
  Inheritance has no `sourceAnchor`: nothing in the source is its text.
- Likewise an [Enum](Enum.md) has an Inheritance to `java.lang.Enum`
  (decision on #18).
- The `implements` clause is not an `Inheritance`: it is an
  [Implementation](Implementation.md).
- [ParametricInheritance](ParametricInheritance.md) is a subclass that adds [TParametricAssociation](../traits/TParametricAssociation.md).
- Order of several inheritances: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TInheritance](../traits/TInheritance.md).
- Subclasses: [ParametricInheritance](ParametricInheritance.md).

## Properties

Properties `Inheritance` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TInheritance](../traits/TInheritance.md): `subclass` (one
[TWithInheritances](../traits/TWithInheritances.md), opposite
`superInheritances`: the subclass), `superclass` (one `TWithInheritances`,
opposite `subInheritances`: the superclass).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
