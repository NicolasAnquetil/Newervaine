# TThrowable

## Purpose

Abstract: represents all types of possible exceptions.

## In Java

Something that can be thrown, caught or declared in a `throws` clause
(JLS 11.1, 14.18, 14.20, 8.4.6). `TException` (so [Exception](../entities/Exception.md))
and [TypeParameter](../entities/TypeParameter.md) are `TThrowable`; a type variable can be used in a
`throws` clause (JLS 8.4.6).

```java
<E extends Throwable> void m() throws E { }   // E: a TypeParameter, a TThrowable
```

## Used by

Directly: [TypeParameter](../entities/TypeParameter.md). Via [TException](TException.md):
[Exception](../entities/Exception.md).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| catchingEntities | [TWithExceptions](TWithExceptions.md) | many | caughtExceptions | yes | | The entities that catch this exception. |
| declaringEntities | [TWithExceptions](TWithExceptions.md) | many | declaredExceptions | yes | | The entities that declare this exception. |
| throwingEntities | [TWithExceptions](TWithExceptions.md) | many | thrownExceptions | yes | | The entities that throw this exception. |

## Open questions

None.
