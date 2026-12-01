# TAttribute

## Purpose

Represents a field of a class: an attribute of its parent type (Famix:
"FamixTAttribute represents a field of a class. It is an attribute of the
parent type."). Extends [TStructuralEntity](TStructuralEntity.md), which
gives it a name, a declared type, incoming accesses, the stub flag and the
source anchor.

## Used by

- [Attribute](../entities/Attribute.md) (directly).
- `AnnotationTypeAttribute`, through `TAnnotationTypeAttribute` (so it also
  has `parentType`; see [metamodel.md](../metamodel.md)).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| hierarchyNestingLevel | Number | one | | yes | | Attribute hierarchy nesting level; computed from the parent type's nesting level. |
| parentType | [TWithAttributes](TWithAttributes.md) | one | attributes | | yes | Type declaring the attribute (Famix: "belongsTo implementation"). |

Inherited from [TStructuralEntity](TStructuralEntity.md) (documented there):
`name`, `typing`, `incomingAccesses`, `isStub`, `sourceAnchor`,
`annotationInstances`, ...

## Parser rules

- `parentType` is the stored, container side: set it on every attribute; the
  parent's `attributes` collection (derived) is its opposite and must contain
  the attribute afterwards.
- `mooseName` = parent type's mooseName + `.` + `name`; it depends on
  `parentType` being set (setting the parent resets the cached name).
- `hierarchyNestingLevel` is derived: do not set it.

## Open questions

- Which entities may be `parentType` is stated by `TWithAttributes`
  (`AnnotationType`, `Enum`, `Interface`, and `Class` / `Exception` through
  `TClass`). Whether `ParametricClass` / `ParametricInterface` attributes are
  attached to the parametric or the generic entity is not settled (see
  [Attribute](../entities/Attribute.md)).
