# Concretization

## Purpose

The relation between a concrete type and a generic type parameter. It is
always triggered by another association, whose target is a parametric entity
whose generic parameter is the target of this concretization.

## In Java

The binding of a type argument (JLS 4.5.1) to the type parameter (JLS 4.4) it
instantiates.

```java
class A<T> { }
class B extends A<String> { }
```

What the metamodel offers:

- Famix defines the source of the association as the `typeArgument`
  ([TTypeArgument](../traits/TTypeArgument.md)): the type argument that
  concretizes the type parameter; and its target as the `typeParameter`
  ([TTypeParameter](../traits/TTypeParameter.md)): the type parameter linked
  to in this relationship.
- `triggeringAssociation` is a
  [TParametricAssociation](../traits/TParametricAssociation.md): one of
  [ParametricInheritance](ParametricInheritance.md),
  [ParametricImplementation](ParametricImplementation.md),
  [ParametricEntityTyping](ParametricEntityTyping.md),
  [ParametricInvocation](ParametricInvocation.md),
  [ParametricReference](ParametricReference.md); `concretizations` is the
  opposite.
- Type arguments are the types that implement `TTypeArgument`: [Class](Class.md),
  [Interface](Interface.md), [Enum](Enum.md),
  [AnnotationType](AnnotationType.md), [PrimitiveType](PrimitiveType.md),
  [TypeParameter](TypeParameter.md) and [Wildcard](Wildcard.md), so
  `List<? extends Number>` and `List<T>` have a type argument too. Their
  `outgoingConcretizations` is the opposite of `typeArgument`.
- Type parameters are the [TypeParameter](TypeParameter.md) entities;
  their `concretizations` (Famix: known concretizations of this type
  parameter) is the opposite of `typeParameter`.
- Famix: a Concretization is always triggered by another association whose
  target is a parametric entity, whose generic parameter is the target of the
  concretization.
- From the modularmoose.org post *Parametrics: the next generation*
  (2025-05-07), the reference for the current model:
  - Parameterized entities (such as `ArrayList<String>`) are not represented
    as entities; only the generic entity (`ArrayList<E>`) is.
  - A parametric association differs from the standard one only in that it
    triggers concretizations. Its target is the parametric entity, which is
    always generic.
  - A parametric association triggers one concretization per type parameter
    of its target: an association that targets `Map<K,V>` triggers two.
  - `ArrayList<String> myAttribute;`: the entity typing between `myAttribute`
    and `ArrayList` is parametric and triggers the concretization of `E` by
    `String`. The post gives the same for a superclass
    (`extends ArrayList<String>`) and an implemented interface
    (`implements List<Float>`).
  - A type argument can be any type except a primitive type.
  - The upper bound of `T` in `<T extends Number>` is `Number`.
- The uses the post does not cover (decisions on #18):
  - A generic method call, with explicit or inferred type arguments
    (`Collections.<String>emptyList()`, `emptyList()`): a
    [ParametricInvocation](ParametricInvocation.md) whose candidate is the
    generic method, with one concretization per type parameter (`T` by
    `String`); a plain Invocation when an inferred type argument cannot be
    resolved.
  - A static call `Box.make()` on a generic class: a plain Invocation; no
    type argument is written for the class.
  - A type parameter as type argument (`class B<T> extends A<T>`,
    `List<T> items;`): a parametric association whose concretization has the
    [TypeParameter](TypeParameter.md) as type argument (`T` of `A` by `T` of
    `B`; `E` by `T`).
  - A wildcard (`List<? extends Number>`): the concretization has the bound
    as type argument (`E` by `Number`); `Object` for a bare `?`.
  - A nested argument (`Map<String, List<Integer>>`): the outer association
    carries `K` by `String` and `V` by the generic `List`; a second
    [ParametricEntityTyping](ParametricEntityTyping.md) to `List` carries `E`
    by `Integer`.
  - A raw type (`List f;`): a plain [EntityTyping](EntityTyping.md), without
    concretization.
- Order of several concretizations: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TConcretization](../traits/TConcretization.md).
- Subclasses: none.

## Properties

Properties `Concretization` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TConcretization](../traits/TConcretization.md): `typeArgument` (one
[TTypeArgument](../traits/TTypeArgument.md), opposite
`outgoingConcretizations`: the type argument), `typeParameter` (one
[TTypeParameter](../traits/TTypeParameter.md), opposite `concretizations`: the
type parameter), `triggeringAssociation` (one
[TParametricAssociation](../traits/TParametricAssociation.md), opposite
`concretizations`: the association that triggers this concretization).

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
