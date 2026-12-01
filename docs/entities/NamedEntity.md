# NamedEntity

## Purpose

A source entity that has a name and can carry annotations. No Famix class
comment; the meaning comes from its traits ([TNamedEntity](../traits/TNamedEntity.md):
"basic name of the entity, not full reference";
[TWithAnnotationInstances](../traits/TWithAnnotationInstances.md): "the set
of annotations associated to the entity").

## In Java

Declared elements that have an identifier: types, methods, packages and
variables (fields, locals, parameters...).

```java
package p;                         // Package
class A {                          // Class
    int f;                         // Attribute (a Variable)
    void m(int x) { int y; }       // Method; Parameter x; LocalVariable y
}
```

Direct subclasses: [ContainerEntity](ContainerEntity.md) (things that contain
others) and `Variable` (things that hold a value; page pending).

## Hierarchy

- Superclass: [SourcedEntity](SourcedEntity.md).
- Traits: [TNamedEntity](../traits/TNamedEntity.md),
  [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md),
  `TEntityMetaLevelDependency` (external, properties unknown).
- Subclasses: [ContainerEntity](ContainerEntity.md), `Variable`.

## Properties

All derived metrics; Famix gives no comment for any of them.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | Metric. |
| fanOut | Number | one | | yes | | Metric. |
| isDead | Boolean | one | | yes | | Metric / flag: the entity is dead code. |
| isRoot | Boolean | one | | yes | | Flag: the entity is a root of the containment tree. |
| numberOfContainedEntities | Number | one | | yes | | Metric. |
| numberOfDeadChildren | Number | one | | yes | | Metric. |
| numberOfExternalClients | Number | one | | yes | | Metric. |
| numberOfExternalProviders | Number | one | | yes | | Metric. |
| numberOfInternalClients | Number | one | | yes | | Metric. |
| numberOfInternalProviders | Number | one | | yes | | Metric. |

## Inherited properties

- [TNamedEntity](../traits/TNamedEntity.md): `name` (simple name).
- [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md):
  `annotationInstances` (many, opposite `annotatedEntity`, derived),
  `numberOfAnnotationInstances` (derived).
- [TSourceEntity](../traits/TSourceEntity.md) (through
  [SourcedEntity](SourcedEntity.md)): `sourceAnchor`, `sourceText`,
  `numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`.
- `SourcedEntity` (no trait): `numberOfJavaNullChecks` (derived).

## Open questions

1. The meaning of the metrics (`fanIn`, `isRoot`, `isDead`...) is not given
   by any source read here, and `isDead` is redefined for attributes in
   [TAttribute](../traits/TAttribute.md).
