# TClassMetrics

## Purpose

Abstract: metrics counting the methods of a class by visibility and by kind
(public, protected, private, accessor, constructor). Famix gives no trait
comment.

## In Java

The methods and constructors declared in a class (JLS 8.4, 8.8) and their
access modifiers (JLS 6.6). All five properties are derived metrics:

```java
class Counter {
    private int n;
    public Counter() { }               // constructor, public
    public int get() { return n; }     // public method
    protected void reset() { n = 0; }  // protected method
    private void inc() { n++; }        // private method
}
```

## Used by

Directly: [Class](../entities/Class.md); hence also
[Exception](../entities/Exception.md) and
[ParametricClass](../entities/ParametricClass.md), which extend `Class`.

Two traits named `TClassMetrics` exist in the VerveineJ metamodel:

| | `famixjavaentities/TClassMetrics` | `famixtraits/TClassMetrics` |
|---|---|---|
| Famix package | Famix-Java-Entities | Famix-Traits |
| Used by an entity | yes: `Class` implements it | no entity implements it |
| Properties | `numberOfProtectedMethods`, `numberOfPrivateMethods`, `numberOfPublicMethods`, `numberOfAccessorMethods`, `numberOfConstructorMethods` | `numberOfLocallyDefinedMethods`, `numberOfAttributesInherited`, `totalNumberOfSubclasses`, `numberOfMethodsOverridden`, `numberOfMethodsInherited`, `numberOfMethodsInHierarchy` |

The two share no property. The entities use the `famixjavaentities` one; this
page documents it. `metamodel.md` lists it as `famixjavaentities.TClassMetrics`
and lists the `famixtraits` one among the traits no entity uses.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| numberOfProtectedMethods | Number | one | | yes | | The number of protected methods in a class. |
| numberOfPrivateMethods | Number | one | | yes | | The number of private methods in a class. |
| numberOfPublicMethods | Number | one | | yes | | The number of public methods in a class. |
| numberOfAccessorMethods | Number | one | | yes | | No Famix comment. |
| numberOfConstructorMethods | Number | one | | yes | | The number of constructor methods in a class. |

Each is derived, as defined in [metrics](../metrics.md).

## Open questions

None.
