# THasKind

## Purpose

Indicator that a method is a setter, getter or constant (the Famix comment
also mentions constructor, which is deprecated here: constructor-ness is a
property of the method itself).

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
| kind | String | one | | | | Tag indicating a setter, getter, constant method; Famix values `'getter'`, `'setter'`, `'constant'`. |
| isConstant | Boolean | one | | yes | | True if the method simply returns a constant. |
| isGetter | Boolean | one | | yes | | True if the method is a getter of an attribute. |
| isSetter | Boolean | one | | yes | | True if the method is a setter on an attribute. |

## Open questions

None.
