# THasSignature

## Purpose

Abstract: the signature of any behavioural entity.

## In Java

The signature of a method or constructor is its name and the types of its
formal parameters (JLS 8.4.2, 8.8.2); the return type is not part of it.

```java
int add(int a, int b) { return a + b; }   // JLS signature: add(int, int)
```

The metamodel stores the signature in a single `String`: the name of the
method and the types of its parameters, as in the JLS signature.

How the text is written (decision on #18):

- type names are simple, as written in the source: `m(String, int)`, not
  `m(java.lang.String, int)`;
- parameter types are separated by `, ` (a comma and a space);
- a type variable is written by its name (`pick(R)`); type arguments,
  arrays and varargs are kept as written (`add(List<String>)`,
  `main(String[])`, `f(int...)`);
- the signature of an [Invocation](../entities/Invocation.md) of a
  constructor (`new X()`) is the signature of the constructor, `X()`.

## Used by

Via [TMethod](TMethod.md): [Method](../entities/Method.md) and its subclasses
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md). Directly:
[Invocation](../entities/Invocation.md) and its subclass [ParametricInvocation](../entities/ParametricInvocation.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| signature | String | one | | | | Signature of the message being sent. |

## Open questions

None.
