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
(`catchingEntities`) the exception ([TWithExceptions](../traits/TWithExceptions.md): opposites
`declaredExceptions`, `thrownExceptions`, `caughtExceptions`).

The Famix `TException` comment mentions an exceptionClass that the
exception points to; neither `TException` nor `Exception` has such a
property. Being a `Class`, an `Exception` has the modifiers,
inheritance and members of [Class](Class.md).

## Hierarchy

- Superclass: [Class](Class.md).
- Traits: [TException](../traits/TException.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md),
  [TCanImplement](../traits/TCanImplement.md), [TWithTypes](../traits/TWithTypes.md).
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
`declaringEntities`, `throwingEntities`, all many [TWithExceptions](../traits/TWithExceptions.md),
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

From [TWithTypes](../traits/TWithTypes.md): `types` (many `TType`, opposite
`typeContainer`: the types declared in the exception class).

## Open questions

None.
