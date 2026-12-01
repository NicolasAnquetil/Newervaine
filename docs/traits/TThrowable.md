# TThrowable

## Purpose

Represents all types of possible exceptions.

## In Java

Something that can be thrown, caught or declared in a `throws` clause
(JLS 11.1, 14.18, 14.20, 8.4.6). `TException` (so [Exception](../entities/Exception.md))
and `TypeParameter` are `TThrowable`; a type variable can be used in a
`throws` clause (JLS 8.4.6).

```java
<E extends Throwable> void m() throws E { }   // E: a TypeParameter, a TThrowable
```

## Used by

Directly: `TypeParameter`. Via [TException](TException.md):
[Exception](../entities/Exception.md).

Extends: nothing.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| catchingEntities | TWithExceptions | many | caughtExceptions | yes | | The entities that catch this exception (no Famix comment on the property). |
| declaringEntities | TWithExceptions | many | declaredExceptions | yes | | The entities that declare this exception (no Famix comment on the property). |
| throwingEntities | TWithExceptions | many | thrownExceptions | yes | | The entities that throw this exception (no Famix comment on the property). |

## Open questions

None.
