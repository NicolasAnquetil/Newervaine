# TLCOMMetrics

## Purpose

Abstract: lack of cohesion in methods metrics of a class. Famix gives no
trait comment.

## In Java

The cohesion of a class (JLS 8.1): whether its methods use the same
attributes (fields). Both properties are derived metrics.

```java
class Point {
    private int x, y;                 // a = 2 attributes
    int getX() { return x; }          // accesses x
    int getY() { return y; }          // accesses y
    void swap() { int t = x; x = y; y = t; }  // accesses x and y
}
```

## Used by

Directly: [Class](../entities/Class.md); hence also
[Exception](../entities/Exception.md) and
[ParametricClass](../entities/ParametricClass.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| lcom2 | Number | one | | yes | | Lack of cohesion in methods 2 (lcom2). |
| lcom3 | Number | one | | yes | | Lack of cohesion in methods 3 (lcom3). |

Famix computes them from m (number of methods, without stubs and
constructors), a (number of attributes) and sum(mA) (sum, over the attributes,
of the number of methods accessing them): lcom2 = 1 - sum(mA)/(m*a), and
lcom3 = (m - sum(mA)/a) / (m - 1). Undefined cases are 0 (lcom2 when m or a is
0; lcom3 when m is 1 or less or a is 0). See [metrics](../metrics.md).

## Open questions

None.
