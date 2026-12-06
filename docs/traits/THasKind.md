# THasKind

## Purpose

Indicator that a method is a setter, getter, constant or constructor.

## In Java

```java
interface I {
    default int one() { return 1; } // kind 'default'
}
class A {
    private int x;
    int getX() { return x; }        // a getter by its shape, but kind not set
    void setX(int v) { x = v; }     // a setter by its shape, but kind not set
}
```

In FamixJava, `kind` is set only to `default`, on the `default` methods of
an interface (`isDefault` is `kind` equal to default). `getter`, `setter`
and `constant` are never set: Famix gives no criterion for them, and they
can be computed from the model. `constructor` is deprecated and never set;
`isConstructor` tells constructors (decisions on #18).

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
