# TCanBeStub

## Purpose

Flags an entity whose attributes are incomplete, either because the entity is
missing or not imported. A stub is an entity known to exist because it is
used but not declared in the analysed source.

## In Java

An entity of a library or of code outside the analysed sources, referenced
from analysed code.

```java
import java.util.List;
class A { List<String> l; }   // List is a stub Interface: used, not declared in the sources
```

## Used by

Extends [TSourceEntity](TSourceEntity.md). Used (directly or via a
super-trait) by: [AnnotationType](../entities/AnnotationType.md),
[AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md),
[Attribute](../entities/Attribute.md), [Class](../entities/Class.md),
[Enum](../entities/Enum.md), [EnumValue](../entities/EnumValue.md),
[Exception](../entities/Exception.md),
[ImplicitVariable](../entities/ImplicitVariable.md),
[Initializer](../entities/Initializer.md), [Interface](../entities/Interface.md),
[LocalVariable](../entities/LocalVariable.md), [Method](../entities/Method.md),
[Package](../entities/Package.md), [Parameter](../entities/Parameter.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md),
[ParametricMethod](../entities/ParametricMethod.md),
[PrimitiveType](../entities/PrimitiveType.md), [Type](../entities/Type.md),
[TypeParameter](../entities/TypeParameter.md),
[UnknownVariable](../entities/UnknownVariable.md),
[Wildcard](../entities/Wildcard.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isStub | Boolean | one | | | | True if the entity is a stub: its attributes are incomplete because it is missing from the analysed source (default false). |

## Open questions

None.
