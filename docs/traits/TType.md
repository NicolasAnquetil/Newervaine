# TType

## Purpose

Abstract: a generic trait representing a type. It has several
specializations for specific kinds of types, the typical one being
[TClass](TClass.md). A type is defined in a container (a `TWithTypes`),
typically a package, but possibly a class (nested classes) or a method
(anonymous classes). A type can have multiple subtypes or supertypes,
modelled by [Inheritance](../entities/Inheritance.md) associations.

## In Java

A type (JLS 4). See [Type](../entities/Type.md) for the Java elements the
type entities stand for and for where a type can be declared.

## Used by

Directly: [Type](../entities/Type.md), hence all its subclasses:
[Class](../entities/Class.md), [Interface](../entities/Interface.md),
[Enum](../entities/Enum.md), [Exception](../entities/Exception.md),
[PrimitiveType](../entities/PrimitiveType.md), [AnnotationType](../entities/AnnotationType.md),
[ParametricClass](../entities/ParametricClass.md), [ParametricInterface](../entities/ParametricInterface.md), [TypeParameter](../entities/TypeParameter.md), [Wildcard](../entities/Wildcard.md).
Extended by [TClass](TClass.md), [TEnum](TEnum.md) and
[TPrimitiveType](TPrimitiveType.md).

Extends [TNamedEntity](TNamedEntity.md), [TCanBeStub](TCanBeStub.md),
[TReferenceable](TReferenceable.md) and `TEntityMetaLevelDependency` (external
trait, no page).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| incomingTypings | TEntityTyping | many | declaredType | yes | | Relations to the entities that have this as type. |
| typeContainer | TWithTypes | one | types | | yes | Container entity to which this type belongs (typically a Package; see Purpose). |

## Open questions

None.
