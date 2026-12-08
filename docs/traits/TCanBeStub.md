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

A stub carries as many properties as its uses reveal (decision on #18), and
at least `name` and `isStub = true`. In particular:

- its package, from the fully qualified name written in the source or
  resolved through an import;
- for a stub method, its `signature`: from the library declaration when the
  method resolves on the classpath (`add(E)`), otherwise its name plus the
  argument types at the call site (decision on #19).

- its entity kind (Class, Interface, Exception, Enum...): the real kind
  from the classpath (JDK, libraries) when it can be resolved; otherwise
  the kind the use implies (`implements X`: Interface, `extends X` in a
  class: Class, `throw`/`catch`: Exception), else Class.

- for a stub method called through a type name (`Type.m()`),
  `isClassSide`: from the classpath when the method can be resolved there,
  otherwise true, as the form of the call implies.

- for a stub type used with type arguments (`List<T>`): it is parametric
  (e.g. a [ParametricInterface](../entities/ParametricInterface.md)) with
  stub [TypeParameter](../entities/TypeParameter.md)s, taken from the
  classpath when it can be resolved (`E` for `List`); otherwise one
  TypeParameter per type argument, named by position (`T1`, `T2`...).

What no use shows (visibility, modifiers, superclass of a library type...)
is not set.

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
