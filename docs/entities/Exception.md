# Exception

## Purpose

The representation of an exception, specific to Java. The class of an
`Exception` is a normal [Class](Class.md): `Exception` is a subclass of
`Class`.

## In Java

A throwable class (JLS 11.1.1: `Throwable` and its subclasses), which can be
thrown (JLS 14.18), caught (JLS 14.20) or declared in a `throws` clause
(JLS 8.4.6).

```java
class MyError extends Exception { }       // a throwable class
void m() throws MyError {                  // declared exception
    try { throw new MyError(); }           // thrown exception
    catch (MyError e) { }                  // caught exception
}
```

The metamodel offers, through `TThrowable`, three relations to the entities
that declare (`declaringEntities`), throw (`throwingEntities`) and catch
(`catchingEntities`) the exception (`TWithExceptions`: opposites
`declaredExceptions`, `thrownExceptions`, `caughtExceptions`).

Famix's `TException` comment says an exception "points to an
exceptionClass"; neither `TException` nor `Exception` has such a property
(see Open questions). Being a `Class`, an `Exception` has the modifiers,
inheritance and members of [Class](Class.md).

## Hierarchy

- Superclass: [Class](Class.md).
- Traits: [TException](../traits/TException.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md),
  `TCanImplement`, `TWithTypes` (pages pending, #32).
- Subclasses: none.

## Properties

Properties `Exception` declares itself (all derived metrics):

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

From [TException](../traits/TException.md) (no property of its own): the
properties of [TClass](../traits/TClass.md) (`isTestCase`, `weightOfAClass`)
and [TThrowable](../traits/TThrowable.md) (`catchingEntities`,
`declaringEntities`, `throwingEntities`, all many `TWithExceptions`,
derived).

From [Class](Class.md): `isJUnit4TestCase`, `isInnerClass` (from
[Type](Type.md)), and the properties `Class` inherits (see its page):
`isAbstract`, `isClassSide`, `isFinal`; `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`; `parentPackage`;
`imports`, `incomingImports`; `interfaceImplementations`;
`outgoingConcretizations`; `lcom2`, `lcom3`; `numberOfAccessorMethods`,
`numberOfConstructorMethods`, `numberOfPrivateMethods`,
`numberOfProtectedMethods`, `numberOfPublicMethods`; `attributes`,
`numberOfAttributes`; `superInheritances`, `subInheritances`,
`hierarchyNestingLevel`, `numberOfDirectSubclasses`, `numberOfSubclasses`,
`subclassHierarchyDepth`; `methods`, `numberOfAbstractMethods`,
`numberOfMethods`, `tightClassCohesion`, `weightedMethodCount`;
`comments`, `hasComments`, `numberOfComments`; `receivingInvocations`;
`typeContainer`, `incomingTypings`, `incomingReferences`,
`lowerBoundedWildcards`, `upperBoundedWildcards`, `name`, `isStub`,
`sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`, `types`,
`numberOfClasses`, `definedAnnotationTypes`, `annotationInstances`,
`numberOfAnnotationInstances`, `numberOfJavaNullChecks`.

From `TWithTypes` (page pending, #32): `types` (many `TType`, opposite
`typeContainer`: the types declared in the exception class).

## Open questions

- `FamixTException` says: "It points to an exceptionClass. The class of a
  FamixTException is a normal FamixTClass." No `exceptionClass` property
  exists in `TException`, `Exception` or the VerveineJ metamodel, and
  `Exception` is itself a subclass of `Class`. Which Java classes are
  instances of `Exception` (every subclass of `Throwable`? only of
  `java.lang.Exception`?) rather than plain `Class` is not defined by the
  sources.
