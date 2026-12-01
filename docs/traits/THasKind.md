# THasKind

## Purpose

Indicator that a method is a setter, getter, constant or constructor.

## In Java

```java
class A {
    private int x;
    int getX() { return x; }        // kind 'getter'
    void setX(int v) { x = v; }     // kind 'setter'
    int one() { return 1; }         // kind 'constant'
}
```

## Used by

Directly: [Method](../entities/Method.md). Via a super-trait:
[Initializer](../entities/Initializer.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| kind | String | one | | | | Tag indicating a setter, getter or constant method. String values `'getter'`, `'setter'`, `'constant'` correspond to Famix's symbols #getter, #setter, #constant. |
| isConstant | Boolean | one | | yes | | Simply returns a constant. |
| isGetter | Boolean | one | | yes | | Getter of an attribute. |
| isSetter | Boolean | one | | yes | | Setter on an attribute. |

Constructor is also a kind: `beConstructor` sets `kind` to constructor and THasKind's `isConstructor` tests it; both are deprecated in favour of a language-specific `isConstructor` on the method.

## Open questions

None.
