# ContainerEntity

## Purpose

Abstract named entity that holds the types and annotation types declared in
it. Famix has no class comment. Famix comment on `types`: "Types contained
(declared) in this entity, if any. #types is declared in ContainerEntity
because different kinds of container can embed types. Types are usually
contained in a Famix.Namespace. But types can also be contained in a
Famix.Class or Famix.Method (in Java with inner classes for example).
Famix.Function can also contain some types such as structs."

## In Java

Elements whose body or scope declares types: packages, types and methods.

```java
package p;                         // Package: contains A
class A {                          // Type: contains Inner
    class Inner { }
    void m() { class Local { } }   // Method: contains Local
}
```

Subclasses: `Package`, `Type`, `Method` (pages pending).

## Hierarchy

- Superclass: [NamedEntity](NamedEntity.md).
- Traits: [TWithTypes](../traits/TWithTypes.md) (through
  [TWithClasses](../traits/TWithClasses.md) and
  [TWithInterfaces](../traits/TWithInterfaces.md)),
  [TWithAnnotationTypes](../traits/TWithAnnotationTypes.md).
- Subclasses: `Package`, `Type`, `Method`.

## Properties

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

None declared: all its properties come from traits.

## Inherited properties

- [TWithTypes](../traits/TWithTypes.md): `types` (many `TType`, opposite
  `typeContainer`, derived): the types declared in the entity.
- [TWithClasses](../traits/TWithClasses.md): `numberOfClasses` (derived; no Famix comment).
- [TWithAnnotationTypes](../traits/TWithAnnotationTypes.md):
  `definedAnnotationTypes` (many, opposite `annotationTypesContainer`,
  derived): the annotation types declared in the entity.
- [TWithInterfaces](../traits/TWithInterfaces.md): no property of its own.
- From [NamedEntity](NamedEntity.md): `name`, `annotationInstances`,
  `numberOfAnnotationInstances`, `fanIn`, `fanOut`, `isDead`, `isRoot`,
  `numberOfContainedEntities`, `numberOfDeadChildren`,
  `numberOfExternalClients`, `numberOfExternalProviders`,
  `numberOfInternalClients`, `numberOfInternalProviders`.
- From [SourcedEntity](SourcedEntity.md) ([TSourceEntity](../traits/TSourceEntity.md)):
  `sourceAnchor`, `sourceText`, `numberOfLinesOfCode`,
  `numberOfLinesOfCodeWithMoreThanOneCharacter`, `numberOfJavaNullChecks`.

## Open questions

1. The Famix comment on `types` mentions Namespace and Function, which
   FamixJava lacks.
