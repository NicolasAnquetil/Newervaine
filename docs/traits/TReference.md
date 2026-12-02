# TReference

## Purpose

A reference is created whenever one manipulates an entity as a variable, for
example when a class is passed as a parameter to a method, when a static method
is invoked on a class, or when a method is referenced as a method and not as a
method invocation. Famix notes that `TReference` was defined between two
container entities, to represent dependencies between containers computed from
the dependencies of their contained entities.

## In Java

See [Reference](../entities/Reference.md). Famix's example:

```java
void a() {
    B bObject = new B();   // not a reference: B is the type of bObject; new B() is an invocation
    B.aStaticMethod();     // the one reference: from a to the class B
}
```

The `referencer` is the source of the association (Famix: from-side) and the
`referredEntity` its target (to-side).

## Used by

[Reference](../entities/Reference.md) and its subclass [ParametricReference](../entities/ParametricReference.md).

Extends [TAssociation](TAssociation.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| referencer | TWithReferences | one | outgoingReferences | | | Source entity making the reference. From-side of the association. |
| referredEntity | TReferenceable | one | incomingReferences | | | Target entity referenced. To-side of the association. |

## Open questions

None.
