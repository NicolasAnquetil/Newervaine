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

## Notes for the parser

- `parentType` is the stored, container side; `attributes` on the parent is
  its derived opposite.
- `mooseName` = parent type's mooseName + `.` + `name`.
- `hierarchyNestingLevel` is derived: not set.

## Open questions

None. `parentType` may be any `TWithAttributes`: `AnnotationType`, `Enum`,
`Interface`, and `Class` / `Exception` through `TClass`, including the
parametric ones (see [Attribute](../entities/Attribute.md)).
