# THasVisibility

## Purpose

Gives an entity a visibility, which is language dependent.

## In Java

The access modifiers `public`, `protected`, `private` (JLS 6.6), or none
(package-private).

```java
public class A {
    private int a;       // 'private'
    protected int b;     // 'protected'
    int c;               // 'package'
    public void m() { }  // 'public'
}
```

`visibility` is a String with one of the values `'public'`, `'private'`,
`'protected'`, `'package'` (package-private).

## Used by

Directly: [AnnotationType](../entities/AnnotationType.md),
[Attribute](../entities/Attribute.md), [Class](../entities/Class.md),
[Enum](../entities/Enum.md), [Exception](../entities/Exception.md),
[Interface](../entities/Interface.md), [Method](../entities/Method.md).
Via a super-trait: [Initializer](../entities/Initializer.md),
[ParametricClass](../entities/ParametricClass.md),
[ParametricInterface](../entities/ParametricInterface.md),
[ParametricMethod](../entities/ParametricMethod.md).

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| visibility | String | one | | | | Visibility of the entity. |
| isPackageVisibility | Boolean | one | | yes | | True for entities with package visibility (`visibility` is `'package'`). |
| isPrivate | Boolean | one | | yes | | True for entities invisible outside their owner scope (`'private'`). |
| isProtected | Boolean | one | | yes | | True for protected entities (`'protected'`). |
| isPublic | Boolean | one | | yes | | True for entities accessible from anywhere (`'public'`). |

## Open questions

None.
