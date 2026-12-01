# NamedEntity

## Purpose

A source entity that has a name and can carry annotations. No Famix class
comment; the meaning comes from its traits ([TNamedEntity](../traits/TNamedEntity.md):
"basic name of the entity, not full reference";
[TWithAnnotationInstances](../traits/TWithAnnotationInstances.md): "the set
of annotations associated to the entity").

## In Java

Declared elements that have an identifier (the name may be absent or
synthetic for anonymous classes): types, methods, packages and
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

All derived; Famix gives no comment for any of them.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |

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

1. No source read here gives the meaning of `fanIn`, `fanOut`, `isDead`,
   `isRoot` and the `numberOf...` properties. Famix redefines `isDead` for
   attributes (`FamixTAttribute>>isDead`: the attribute is accessed only by
   its accessors and those are all dead).
