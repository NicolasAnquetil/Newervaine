# TWithStatements

## Purpose

Abstract: a behavioural entity whose body contains statements. It brings the
dependencies a body can make (accesses, invocations, references).

## In Java

The statements of the body of a method, constructor or initializer
(JLS 14.2 for blocks, 8.4.7, 8.6, 8.7). The metamodel has no entity for a
statement: it keeps only their number (`numberOfStatements`) and the
associations they produce.

```java
void m() {
    int a = 1;      // statements of the body
    a++;
}
```

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

Extends: [TCanBeStub](TCanBeStub.md), [TWithAccesses](TWithAccesses.md),
[TWithInvocations](TWithInvocations.md),
[TWithReferences](TWithReferences.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfStatements | Number | one | | yes | | The number of statements. |

`Method` redeclares `numberOfStatements` as not derived; the
trait declares it derived.

## Open questions

None.
