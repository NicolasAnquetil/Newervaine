# TAssociation

## Purpose

Abstract: a relationship between two entities. It defines a polymorphic API
refined by the specific associations: essentially source, target, `next` and
`previous`. Famix calls source and target "from" and "to".

## In Java

Famix defines the source and the target of an association as accessors that
each specific association binds to one of its own properties: for an
inheritance, the source is the `subclass` and the target the `superclass`; for
an implementation, the `implementingClass` and the `interface`; for a typing,
the `typedEntity` and the `declaredType`. `source` and `target` are not
properties of the metamodel; each association documents its two ends. A target
may be a single entity or a collection.

`next` and `previous` give the order of appearance of the associations in the
code, calculated within a particular relationship. Famix's example: in
`void a() { b(); c(); }`, the invocation from `a` to `b` and the one from `a`
to `c` are bound together and navigated with `previous` and `next`.

An association has a `sourceAnchor`, like other sourced entities; the range it
covers for each association is listed on
[IndexedFileAnchor](../entities/IndexedFileAnchor.md).

## Used by

Through its sub-traits: [Inheritance](../entities/Inheritance.md) and
[ParametricInheritance](../entities/ParametricInheritance.md) ([TInheritance](TInheritance.md)),
[Implementation](../entities/Implementation.md) and
[ParametricImplementation](../entities/ParametricImplementation.md) ([TImplementation](TImplementation.md)),
[EntityTyping](../entities/EntityTyping.md) and [ParametricEntityTyping](../entities/ParametricEntityTyping.md)
([TEntityTyping](TEntityTyping.md)), [Import](../entities/Import.md)
([TImport](TImport.md)), [Access](../entities/Access.md) ([TAccess](TAccess.md)), [Concretization](../entities/Concretization.md),
[Invocation](../entities/Invocation.md) ([TInvocation](TInvocation.md)),
[ParametricInvocation](../entities/ParametricInvocation.md), [Reference](../entities/Reference.md)
([TReference](TReference.md)), [ParametricReference](../entities/ParametricReference.md).
No entity implements it directly.

Extends [TSourceEntity](TSourceEntity.md) and
`TAssociationMetaLevelDependency` (external trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| next | TAssociation | one | previous | yes | | Next association in an ordered collection of associations. Currently not supported by the Moose importer |
| previous | TAssociation | one | next | | | Previous association in an ordered collection of associations. Currently not supported by the Moose importer |

## Open questions

None.
