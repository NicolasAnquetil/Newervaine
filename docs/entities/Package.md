# Package

## Purpose

A package in the source language: a means to group entities, without any
bearing on lexical scoping. A package contains its packageable entities
(`childEntities`), among them other packages.

## In Java

A package (JLS 7.1, 7.4): a named group of compilation units, declared by a
package declaration at the top of a compilation unit.

```java
package a.b.c;          // package declaration (JLS 7.4.1): the package a.b.c
import java.util.List;  // 'java.util' is another package, here only used (see Import)
class A { }             // A belongs to the package a.b.c
```

- Unnamed (default) package (JLS 7.4.2): a compilation unit without package
  declaration belongs to an unnamed package; a type in it cannot be imported
  (JLS 7.5). The metamodel has no flag for the unnamed package: it is the
  `Package` named `<default-package>`.
- Nested names: in `a.b.c`, JLS 7.1 says that the packages `a`, `a.b` and
  `a.b.c` are unrelated as far as access is concerned, but their names are
  hierarchical. The metamodel offers `parentPackage` (a `TPackage`, opposite
  `childEntities`), optional, so a package can have a parent package and
  child packages. `name` is the basic name, not the full reference; the
  qualified name is built by `mooseNameOn:` of `FamixJavaPackage`, which
  writes the parent package's name, a dot, then the name.
  A dotted package name is split into nested packages (decision on #18):
  `java.lang` is a Package `lang` whose `parentPackage` is a Package `java`.
- FamixJava represents Java packages with `Package`; Famix's generic
  Namespace does not exist in FamixJava.
- A Package has no `sourceAnchor`: a Java package spans several files
  (decision on #18). Its `numberOfLinesOfCode` is then the sum of those of
  its contained entities (Famix `computeNumberOfLinesOfCode`, see
  [metrics](../metrics.md)).

## Hierarchy

- Superclass: [ContainerEntity](ContainerEntity.md).
- Traits: [TImportable](../traits/TImportable.md),
  [TPackage](../traits/TPackage.md),
  [TPackageable](../traits/TPackageable.md),
  [TWithComments](../traits/TWithComments.md).
- Subclasses: none.

## Properties

Properties `Package` declares itself (all derived metrics):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| abstractness | Number | one | | yes | | Ratio between the number of abstract classes and the total number of classes in the package, in [0, 1]: 0 means fully concrete, 1 fully abstract. |
| afferentCoupling | Number | one | | yes | | Number of classes that depend upon this package. |
| bunchCohesion | Number | one | | yes | | Cohesion of the package, Bunch formula; inner and anonymous classes are considered. |
| distance | Number | one | | yes | | D = A + I - 1: distance of the package to the main sequence, where A is abstractness and I instability. |
| efferentCoupling | Number | one | | yes | | Number of classes the package depends upon. |
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| instability | Number | one | | yes | | I = Ce / (Ce + Ca) in [0, 1]: 0 means maximally stable, 1 unstable. |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| martinCohesion | Number | one | | yes | | Cohesion of the package as defined by Robert C. Martin. |
| numberOfClientPackages | Number | one | | yes | | Number of packages that depend on this package. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfMethods | Number | one | | yes | | Number of methods in the package. |
| relativeImportanceForSystem | Number | one | | yes | | Number of client packages normalized by the total number of packages. |

## Inherited properties

From [TPackage](../traits/TPackage.md): `childEntities` (many
[TPackageable](../traits/TPackageable.md), opposite `parentPackage`,
derived: the entities contained in the package), `weightedMethodCount`
(derived).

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

None.
