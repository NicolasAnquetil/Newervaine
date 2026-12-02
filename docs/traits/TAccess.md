# TAccess

## Purpose

An access to a variable by a behavioural entity (a method). For example, if
the method `foo` accesses the attribute `x`, the access goes from `foo` to
`x`. It can be tagged as read or write using `isWrite`. For each access in the
source code, there is one access, even from the same behavioural entity
towards the same variable.

## In Java

The use of a variable in a method body, see [Access](../entities/Access.md).

```java
class A {
    int x;
    void foo() { x = 1; }   // write access from foo to x
}
```

The `accessor` is the source of the association (Famix: from-side) and the
`candidates` are its target (to-side). Famix reads the target of an access
as one `variable` when there is exactly one candidate, and fails otherwise.

## Used by

[Access](../entities/Access.md), directly.

Extends [TAssociation](TAssociation.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| accessor | TWithAccesses | one | accesses | | | Behavioural entity making the access to the variable. From-side of the association. |
| candidates | TAccessible | many | incomingAccesses | yes | | Variables that can be the accessed variable. To-side of the association. Most of the time it will be only one variable, but some languages might have several candidates. |
| isRead | Boolean | one | | yes | | Read access. Famix: false when `isWrite` is unset, otherwise the negation of `isWrite`. |
| isReadWriteUnknown | Boolean | one | | yes | | No Famix comment. Famix computes it as: `isWrite` is unset. |
| isWrite | Boolean | one | | | | Write access. Default value: false. |

## Open questions

None.
