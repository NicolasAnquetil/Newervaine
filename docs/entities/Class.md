# Class

## Purpose

An entity that can build new instances. A `Class` is a [Type](Type.md),
therefore it is involved in supertype / subtype relationships and it holds
attributes and methods. A class is typically scoped in a package; nested or
anonymous classes are modelled by setting the container of the class to a
class or to a method, respectively.

## In Java

A class declaration (JLS 8.1) or a class instance creation expression with a
class body (JLS 15.9.5).

```java
package p;
public class Top {                       // top-level class (JLS 7.6)
    static class Nested { }              // static member class (JLS 8.5)
    class Inner { }                      // non-static member (inner) class (JLS 8.1.3)
    void m() {
        class Local { }                  // local class (JLS 14.3)
        Object o = new Object() { };     // anonymous class (JLS 15.9.5)
    }
}
```

In the JLS, an inner class excludes static member classes (JLS 8.1.3), while
Famix `isInnerClass` is true for any type whose container is not a package
(so for static member classes too).

What the metamodel offers for each kind (all are `Class`; there is no
subclass per kind):

- Top-level class: `parentPackage` (a `TPackage`, through `TPackageable`) and
  `typeContainer` (a [TWithTypes](../traits/TWithTypes.md)); `isInnerClass` is false when the
  container is a package. Both are set to the package (decision on #18).
- Nested (static member) class and inner (non-static member) class: the
  container is the enclosing `Class`; `isInnerClass` is true for both. The
  `static` modifier is `isClassSide` ([TCanBeClassSide](../traits/TCanBeClassSide.md)).
  The metamodel has no other property telling nested from inner.
- Local class and anonymous class: Famix says an extractor can set the
  container of a class to a method for anonymous classes (`TClass`, `TType`).
  The metamodel has no property for local classes, nor an
  `isAnonymousClass` property: Famix defines `isAnonymousClass` only as a
  method (see [Type](Type.md)).
  Decisions on #18: the `typeContainer` of a local class is the enclosing
  method. An anonymous class is named `_Anonymous` followed by the name of
  its supertype in parentheses: `new Runnable() { ... }` gives a Class
  named `_Anonymous(Runnable)`.
  An anonymous class is linked to the supertype written after `new`: an
  [Implementation](Implementation.md) to `I` for `new I() { }` (plus the
  Inheritance to `Object` of a class without `extends`), an
  [Inheritance](Inheritance.md) to `C` for `new C() { }`. Its creation is
  an [Invocation](Invocation.md) of the constructor of `C` matching the
  arguments for `new C(args) { }`, and no Invocation for `new I() { }`.
- Modifiers: `isAbstract` (`abstract`), `isFinal` (`final`), `isClassSide`
  (`static`) and `visibility`. The metamodel has nothing for `sealed`,
  `non-sealed` or `permits` (JLS 8.1.1.2, 8.1.6), and nothing for `strictfp`.
- Records (JLS 8.10): the metamodel has no `Record`.
- A class that is used but not declared in the analysed code is a stub
  (`isStub`).
- Famix's `TClass` comment adds that a `TClass` can represent a Java interface
  by setting an `isInterface` property; FamixJava has a separate
  [Interface](Interface.md) entity instead.
- Annotation types (JLS 9.6) are [AnnotationType](AnnotationType.md), a separate entity;
  [Enum](Enum.md) and [Exception](Exception.md) are other
  entities (`Exception` is a subclass of `Class`).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TClass](../traits/TClass.md),
  [TCanBeAbstract](../traits/TCanBeAbstract.md),
  [TCanBeClassSide](../traits/TCanBeClassSide.md),
  [TCanBeFinal](../traits/TCanBeFinal.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImportable](../traits/TImportable.md),
  [TPackageable](../traits/TPackageable.md),
  [TWithImports](../traits/TWithImports.md),
  [TCanImplement](../traits/TCanImplement.md), [TTypeArgument](../traits/TTypeArgument.md), [TLCOMMetrics](../traits/TLCOMMetrics.md),
  [TClassMetrics](../traits/TClassMetrics.md) (Java trait).
- Subclasses: [Exception](Exception.md), [ParametricClass](ParametricClass.md).

## Properties

Properties `Class` declares itself (all derived):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isJUnit4TestCase | Boolean | one | | yes | | True if the class is considered a JUnit 4 test: at least one of its methods is a JUnit 4 test. |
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

From [TClass](../traits/TClass.md): `isTestCase`, `weightOfAClass` (derived).

From [TCanBeAbstract](../traits/TCanBeAbstract.md): `isAbstract`; from
[TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide`; from
[TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`; from
[THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TPackageable](../traits/TPackageable.md): `parentPackage` (one
`TPackage`, container, opposite `childEntities`: the package containing the
class).

From [TImportable](../traits/TImportable.md): `incomingImports` (many
[TImport](../traits/TImport.md), opposite `importedEntity`, derived: the
imports of this class). From [TWithImports](../traits/TWithImports.md):
`imports` (many `TImport`, opposite `importingEntity`, derived).

From [TCanImplement](../traits/TCanImplement.md): `interfaceImplementations` (many
`TImplementation`, opposite `implementingClass`, derived: implementation
relationships).

From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations` (many
[TConcretization](../traits/TConcretization.md), opposite `typeArgument`, derived: concretizations where
this type is the type argument).

From [TLCOMMetrics](../traits/TLCOMMetrics.md): `lcom2`, `lcom3` (derived; lack of
cohesion in methods 2 and 3). From [TClassMetrics](../traits/TClassMetrics.md) (Java trait): `numberOfAccessorMethods` (no Famix comment),
`numberOfConstructorMethods`, `numberOfPrivateMethods`,
`numberOfProtectedMethods`, `numberOfPublicMethods` (derived; number of
such methods in the class).

From [TWithAttributes](../traits/TWithAttributes.md), [TWithInheritances](../traits/TWithInheritances.md), [TWithMethods](../traits/TWithMethods.md): `attributes` (many `TAttribute`, opposite `parentType`, derived),
`numberOfAttributes`; `superInheritances` (many `TInheritance`, opposite
`subclass`, derived: known superclasses), `subInheritances` (opposite
`superclass`, derived: known subclasses), `hierarchyNestingLevel`,
`numberOfDirectSubclasses`, `numberOfSubclasses`,
`subclassHierarchyDepth`; `methods` (many [TMethod](../traits/TMethod.md), opposite
`parentType`, derived), `numberOfAbstractMethods`, `numberOfMethods`,
`tightClassCohesion`, `weightedMethodCount`. From `TWithComments`
(see [TWithComments](../traits/TWithComments.md)): `comments`,
`hasComments`, `numberOfComments`. From [TInvocationsReceiver](../traits/TInvocationsReceiver.md): `receivingInvocations` (many `TInvocation`, opposite `receiver`,
derived).

From [Type](Type.md): `isInnerClass`, and the properties inherited by
`Type` from [TType](../traits/TType.md) (`typeContainer`, `incomingTypings`),
[TReferenceable](../traits/TReferenceable.md) (`incomingReferences`), [TBound](../traits/TBound.md)
(`lowerBoundedWildcards`, `upperBoundedWildcards`), [TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md) (`name`, `isStub`),
[TSourceEntity](../traits/TSourceEntity.md) (`sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`), [ContainerEntity](ContainerEntity.md) (`types`,
`numberOfClasses`, `definedAnnotationTypes`),
[NamedEntity](NamedEntity.md) (`annotationInstances`,
`numberOfAnnotationInstances`) and [SourcedEntity](SourcedEntity.md)
(`numberOfJavaNullChecks`).

## Open questions

None.
