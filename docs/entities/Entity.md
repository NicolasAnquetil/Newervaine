# Entity

## Purpose

Abstract root of all FamixJava entities. It extends the Moose class
`org.moosetechnology.model.famix.moose.Entity`, which is outside the
sources documented here. Famix has no class comment for it.

## In Java

Everything the model contains: program elements (types, methods, fields,
packages), their relations (inheritance, invocation, access, reference...)
and source-related helpers (source anchors, comments).

```java
package p; class A extends B { int f; }  // Package, Class, Inheritance, Attribute: all Entities
```

Direct subclasses: [SourcedEntity](SourcedEntity.md) (program elements and
annotations), and the relations and helpers [Access](Access.md), [Concretization](Concretization.md),
[EntityTyping](EntityTyping.md), [Implementation](Implementation.md),
[Import](Import.md), [Inheritance](Inheritance.md), [Invocation](Invocation.md),
[Reference](Reference.md), `SourceAnchor`, `SourceLanguage` (pages pending for those
without a link).

## Hierarchy

- Superclass: `org.moosetechnology.model.famix.moose.Entity` (external).
- Traits: none declared. The external traits `TEntityMetaLevelDependency`
  and `TAssociationMetaLevelDependency` are used further down; their
  properties are not known here.
- Subclasses: [SourcedEntity](SourcedEntity.md), [Access](Access.md), [Concretization](Concretization.md),
  [EntityTyping](EntityTyping.md), [Implementation](Implementation.md),
  [Import](Import.md), [Inheritance](Inheritance.md), [Invocation](Invocation.md),
  [Reference](Reference.md), `SourceAnchor`, `SourceLanguage`.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared.

## Inherited properties

None: the external superclass contributes no property in the inventory.

## Open questions

None.
