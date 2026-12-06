# Access

## Purpose

An access to a variable by a behavioural entity (a method). For example, if the
method `foo` accesses the attribute `x`, there is an access from `foo` (the
accessor) to `x` (the accessed variable). It can be tagged as read or write.
For each access in the source code, there is one access, even from the same
behavioural entity to the same variable.

## In Java

The use of a variable in the body of a method: a field (JLS 15.11), a
parameter or a local variable, named in an expression (JLS 6.5).

```java
class A {
    int x;
    void foo() {
        int y = x;   // read access from foo to x
        x = y + 1;   // write access from foo to x, read access from foo to y
    }
}
```

What the metamodel offers:

- The ends of an `Access` are the `accessor`, a
  [TWithAccesses](../traits/TWithAccesses.md) ([Method](Method.md),
  [Initializer](Initializer.md) or [ParametricMethod](ParametricMethod.md)),
  and the `candidates`, a collection of
  [TAccessible](../traits/TAccessible.md): [Attribute](Attribute.md),
  [Parameter](Parameter.md), [LocalVariable](LocalVariable.md),
  [EnumValue](EnumValue.md), [ImplicitVariable](ImplicitVariable.md),
  [UnknownVariable](UnknownVariable.md) and [AnnotationTypeAttribute](AnnotationTypeAttribute.md). Famix:
  most of the time there is only one candidate, but some languages might have
  several.
- Read versus write: `isWrite` is a `Boolean`, false by default, and Famix
  answers false when it is unset. `isRead` is derived: false when `isWrite` is
  unset, otherwise the negation of `isWrite`. `isReadWriteUnknown` is derived
  and is true when `isWrite` is unset: an unset access is neither read nor
  write. `isWrite` is a single `Boolean`; the metamodel has no way to mark an
  access as both read and write (such as `x += 1`, JLS 15.26.2, or `x++`,
  JLS 15.14.2).
- Famix has no property telling the access of a field through `this.x` from the
  access of a field named `x` alone: the receiver of the access is not recorded
  in `Access`. Writing `this` is itself an Access to the `this`
  [ImplicitVariable](ImplicitVariable.md) of the method (decision on #18).
- Order of several accesses: `previous` and `next` of
  [TAssociation](../traits/TAssociation.md).
- A variable declared with an initializer (`Runnable r = ...;`) is written:
  a write Access from the method to `r`, as a field initializer is a write
  Access from its `<Initializer>` (decision on #18).

## Hierarchy

- Superclass: [Entity](Entity.md).
- Traits: [TAccess](../traits/TAccess.md).
- Subclasses: none.

## Properties

Properties `Access` declares itself, with no trait: none. All of its
properties come from traits (the class redeclares them).

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TAccess](../traits/TAccess.md): `accessor` (one
[TWithAccesses](../traits/TWithAccesses.md), opposite `accesses`: the
behaviour making the access), `candidates` (many
[TAccessible](../traits/TAccessible.md), opposite `incomingAccesses`,
derived: the accessed variables), `isWrite`, and derived `isRead`,
`isReadWriteUnknown`.

From [TAssociation](../traits/TAssociation.md): `next` (one `TAssociation`,
opposite `previous`, derived), `previous` (one `TAssociation`, opposite
`next`).

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

## Open questions

None.
