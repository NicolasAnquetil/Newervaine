# TWithComments

## Purpose

Gives an entity a list of comments ([Comment](../entities/Comment.md)).

## Used by

Directly: [AnnotationType](../entities/AnnotationType.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md),
[Attribute](../entities/Attribute.md), [Enum](../entities/Enum.md),
[EnumValue](../entities/EnumValue.md), [Interface](../entities/Interface.md),
[LocalVariable](../entities/LocalVariable.md), [Method](../entities/Method.md),
[Package](../entities/Package.md), [Parameter](../entities/Parameter.md).
Via a super-trait: [Class](../entities/Class.md),
[Exception](../entities/Exception.md),
[Initializer](../entities/Initializer.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| comments | TComment | many | commentedEntity | yes | | List of comments for the entity. |
| hasComments | Boolean | one | | yes | | The entity has at least one comment. |
| numberOfComments | Number | one | | yes | | Number of comments of the entity; comments of children entities are not counted (for a class, those of the class, not of its methods or parameters). |

## Open questions

None.
