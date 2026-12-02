# TWithInheritances

## Purpose

Abstract: an entity that takes part in inheritance relationships, as a
subclass of its known superclasses and as a superclass of its known subclasses.

## In Java

The `extends` clause of a class (JLS 8.1.4) and of an interface (JLS 9.1.3):

```java
class B extends A { }     // an inheritance: subclass B, superclass A
interface J extends I { } // an inheritance: subclass J, superclass I
```

## Used by

Directly: [Interface](../entities/Interface.md), [Enum](../entities/Enum.md),
[AnnotationType](../entities/AnnotationType.md), and (via [TClass](TClass.md)) [Class](../entities/Class.md)
with its subclasses [Exception](../entities/Exception.md),
[ParametricClass](../entities/ParametricClass.md); [ParametricInterface](../entities/ParametricInterface.md) via [Interface](../entities/Interface.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| superInheritances | TInheritance | many | subclass | yes | | Superinheritance relationships, i.e. known superclasses of this type. |
| subInheritances | TInheritance | many | superclass | yes | | Subinheritance relationships, i.e. known subclasses of this type. |
| hierarchyNestingLevel | Number | one | | yes | | The nesting of a class inside the hierarchy. |
| subclassHierarchyDepth | Number | one | | yes | | The depth of the class hierarchy for which I am the root. |
| numberOfSubclasses | Number | one | | yes | | The number of subclasses of a class. |
| numberOfDirectSubclasses | Number | one | | yes | | The number of direct subclasses. |

See [Inheritance](../entities/Inheritance.md).

## Open questions

None.
