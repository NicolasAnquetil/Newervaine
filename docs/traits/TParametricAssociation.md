# TParametricAssociation

## Purpose

Abstract: an association that is linked to a parameter concretization.

## In Java

An association between entities that has a parametric entity as its target
and so triggers concretizations: the `extends` and `implements` clauses, the
declared type of a variable or method, an invocation, a reference.

```java
class A<T> { }
class B extends A<String> { }    // the inheritance B -> A triggers the concretization String -> T
```

Famix: a [Concretization](../entities/Concretization.md) is always triggered by
another association whose target is a parametric entity
([TParametricEntity](TParametricEntity.md)), whose generic parameter is the
target of the concretization; `concretizations` here and
`triggeringAssociation` there are opposites.

## Used by

[ParametricInheritance](../entities/ParametricInheritance.md),
[ParametricImplementation](../entities/ParametricImplementation.md),
[ParametricEntityTyping](../entities/ParametricEntityTyping.md),
[ParametricInvocation](../entities/ParametricInvocation.md),
[ParametricReference](../entities/ParametricReference.md) (directly).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| concretizations | [TConcretization](TConcretization.md) | many | triggeringAssociation | yes | | The parameter concretizations associated with this association. |

## Open questions

None.
