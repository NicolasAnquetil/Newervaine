# THasKind

## Purpose

Indicator that a method is a setter, getter or constant.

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

`beConstructor` / `isConstructor` are deprecated in Famix's THasKind in favour of the method's own `isConstructor` (deprecation in FamixTHasKind.trait.st).

## Open questions

None.
