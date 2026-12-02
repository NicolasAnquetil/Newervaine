# TWithExceptions

## Purpose

Abstract: an entity that declares, throws and catches exceptions.

## In Java

The three ways a method deals with an exception:

```java
void read() throws IOException {      // declared: throws clause (JLS 8.4.6)
    try {
        work();
    } catch (IllegalStateException e) {   // caught: catch clause (JLS 14.20)
        throw new RuntimeException(e);    // thrown: throw statement (JLS 14.18)
    }
}
```

What the metamodel offers: three many-valued relations to
[TThrowable](TThrowable.md) (so [Exception](../entities/Exception.md) and
[TypeParameter](../entities/TypeParameter.md)), each with its derived opposite on the throwable side.
Each relation links the method to the exceptions; there is no entity for a
`throws` clause, a `throw` statement or a `catch` clause, and no location
for them.

## Used by

Directly: [Method](../entities/Method.md). Via `Method`:
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| thrownExceptions | [TThrowable](TThrowable.md) | many | throwingEntities | | | The exceptions thrown by the method. |
| caughtExceptions | [TThrowable](TThrowable.md) | many | catchingEntities | | | The exceptions caught by the method. |
| declaredExceptions | [TThrowable](TThrowable.md) | many | declaringEntities | | | The exceptions declared by the method. |

## Open questions

None.
