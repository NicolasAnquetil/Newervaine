# Package

## Purpose

A package in the source language: a means to group entities, without any
bearing on lexical scoping. A package contains its packageable entities
(`childEntities`), among them other packages, and can have comments.

## In Java

A package (JLS 7.1, 7.4): a named group of compilation units, declared by a
package declaration at the top of a compilation unit.

```java
package a.b.c;          // package declaration (JLS 7.4.1): the package a.b.c
import java.util.List;  // 'java.util' is another package, here only used (see Import)
class A { }             // A belongs to the package a.b.c
```

- Unnamed (default) package (JLS 7.4.2): a compilation unit without package
  declaration belongs to an unnamed package, which cannot be imported. The
  metamodel has no dedicated flag for it (see Open questions).
- Nested names: in `a.b.c`, JLS 7.1 says that the packages `a`, `a.b` and
  `a.b.c` are unrelated as far as access is concerned, but their names are
  hierarchical. The metamodel offers `parentPackage` (a `TPackage`, opposite
  `childEntities`), so a package can have a parent package and child
  packages, and `name` is the basic name, not the full reference (the
  qualified name is built by walking `parentPackage`).
- Packages the analysed code only uses (for example `java.util`) are
  stubs (`isStub`): used but not declared entities.

## Hierarchy

- Superclass: [ContainerEntity](ContainerEntity.md).
- Traits: [TImportable](../traits/TImportable.md),
  [TPackage](../traits/TPackage.md),
  [TPackageable](../traits/TPackageable.md),
  [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `Package` declares itself, with no trait (all derived metrics):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| abstractness | Number | one | | yes | | Ratio between the number of abstract classes and the total number of classes in the package, in [0, 1]: 0 means fully concrete, 1 fully abstract. |
| afferentCoupling | Number | one | | yes | | Number of classes that depend upon this package. |
| bunchCohesion | Number | one | | yes | | Cohesion of the package, Bunch formula; inner and anonymous classes are considered. |
| distance | Number | one | | yes | | D = A + I - 1: distance of the package to the main sequence, where A is abstractness and I instability. |
| efferentCoupling | Number | one | | yes | | Number of classes the package depends upon. |
| fanIn | Number | one | | yes | | Number of incoming dependencies (metric). |
| fanOut | Number | one | | yes | | Number of outgoing dependencies (metric). |
| instability | Number | one | | yes | | I = Ce / (Ce + Ca) in [0, 1]: 0 means maximally stable, 1 unstable. |
| isDead | Boolean | one | | yes | | Dead entity (metric). |
| isRoot | Boolean | one | | yes | | Root of the containment tree (metric). |
| martinCohesion | Number | one | | yes | | Cohesion of the package as defined by Robert C. Martin. |
| numberOfClientPackages | Number | one | | yes | | Number of packages that depend on this package. |
| numberOfContainedEntities | Number | one | | yes | | Metric. |
| numberOfDeadChildren | Number | one | | yes | | Metric. |
| numberOfExternalClients | Number | one | | yes | | Metric. |
| numberOfExternalProviders | Number | one | | yes | | Metric. |
| numberOfInternalClients | Number | one | | yes | | Metric. |
| numberOfInternalProviders | Number | one | | yes | | Metric. |
| numberOfMethods | Number | one | | yes | | Number of methods in the package. |
| relativeImportanceForSystem | Number | one | | yes | | Number of client packages normalized by the total number of packages. |

## Inherited properties

From [TPackage](../traits/TPackage.md): `childEntities` (many
[TPackageable](../traits/TPackageable.md), opposite `parentPackage`,
derived: the entities contained in the package), `weightedMethodCount`
(derived), and through its super-traits `name` (String),
`isStub` (Boolean).

From [TPackageable](../traits/TPackageable.md): `parentPackage` (one
`TPackage`, container, opposite `childEntities`: the package containing this
one).

From [TImportable](../traits/TImportable.md): `incomingImports` (many
[TImport](../traits/TImport.md), opposite `importedEntity`, derived: the
imports of this package).

From [TWithComments](../traits/TWithComments.md): `comments` (opposite
`commentedEntity`, derived), `hasComments`, `numberOfComments` (derived).

From [TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md): `name`, `isStub`.

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [ContainerEntity](ContainerEntity.md): `types`, `numberOfClasses`,
`definedAnnotationTypes`; from [NamedEntity](NamedEntity.md):
`annotationInstances`, `numberOfAnnotationInstances`; from
[SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived metric).

## Open questions

- The metamodel has no flag or documented value for the unnamed (default)
  package of JLS 7.4.2: `name` defaults to nil and Famix says nothing about
  an unnamed package. Is the unnamed package a `Package` (with which `name`),
  or is it not represented?
- `name` is the basic name, and `mooseName` prefixes the parent package's
  name (so `c` with parent `b` with parent `a`). Famix does not say whether a
  package `a.b.c` without declared `a` and `a.b` must still have parent
  packages `a.b` and `a`, or may hold `a.b.c` as its name.
