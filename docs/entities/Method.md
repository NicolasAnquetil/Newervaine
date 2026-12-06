# Method

## Purpose

A behaviour in an object-oriented language, always contained in a parent
type: it has parameters, local variables and implicit variables, a body that
makes accesses, invocations and references, and it can declare, throw and
catch exceptions.

## In Java

A method (JLS 8.4) or a constructor (JLS 8.8) declared in the body of a
class, enum, interface or annotation type.

```java
interface I {
    void abstractOne();                       // interface method without body (JLS 9.4)
    default void def() { }                    // default method (JLS 9.4)
    static void util() { }                    // static method (JLS 9.4)
}
abstract class A implements I {
    A(int x) { }                              // constructor (JLS 8.8)
    abstract int f(int a) throws Exception;   // abstract method with a throws clause (JLS 8.4.3.1, 8.4.6)
    static synchronized void g() { }          // static, synchronized method (JLS 8.4.3.2, 8.4.3.6)
    public final int h() { return 1; }        // visibility, final (JLS 8.4.3)
}
```

What the metamodel offers:

- Modifiers: `isAbstract` (`abstract`), `isClassSide` (`static`: Famix says
  an entity can be declared class side, that is static), `isFinal`
  (`final`), `isSynchronized` (`synchronized`) and `visibility`. The metamodel
  has nothing for `native` or `strictfp`.
- Default methods (JLS 9.4): `isDefault`, which Famix defines as `kind` equal
  to default. [THasKind](../traits/THasKind.md) itself lists getter, setter,
  constant and constructor as kinds.
- Interface methods (JLS 9.4) are `Method`s whose `parentType` is an
  [Interface](Interface.md). Famix's `isMethodDefinition` is false for an
  abstract method and, in an interface, true only for a default or static
  method.
  An interface method without body is `isAbstract` true, even without the
  `abstract` keyword; a default or static one is not (decision on #18).
- Constructors (JLS 8.8): there is no `Constructor` entity. A constructor is
  what Java considers a constructor; it is recognised by its name, equal to
  the name of its class, and by having no return type (typing nil or a
  declared type named `void`), the criterion of
  `FamixJavaInitializer>>isConstructor`. `isConstructor` is derived.
  `THasKind` has `beConstructor` and a `constructor` kind, both deprecated.
  A constructor has no `typing` (decision on #18).
  A class that declares no constructor has no constructor Method: the
  default constructor (JLS 8.8.9) is not in a model (decision on #18).
- Static and instance initializers (JLS 8.7, 8.6) and field initializers are
  [Initializer](Initializer.md), a subclass of `Method`. A `Method` answers
  `isInitializer` false.
- Lambda expressions (JLS 15.27): the Famix traits `TLambda` and
  `TWithLambdas` exist, but no FamixJava entity uses them. `Method` does not
  implement `TWithLambdas`: the metamodel has no entity for a lambda.
  The accesses and invocations of a lambda body belong to the enclosing
  method (accessor, sender), and the lambda parameters are
  [LocalVariable](LocalVariable.md)s of that method (decisions on #18).
- Generic methods (JLS 8.4.4): [ParametricMethod](ParametricMethod.md) is a
  subclass of `Method`.
- Parameters, local variables, implicit variables (`this`, `super`): see
  [TWithParameters](../traits/TWithParameters.md),
  [TWithLocalVariables](../traits/TWithLocalVariables.md),
  [TWithImplicitVariables](../traits/TWithImplicitVariables.md).
- Exceptions: `declaredExceptions` (`throws` clause), `thrownExceptions` and
  `caughtExceptions`, see [TWithExceptions](../traits/TWithExceptions.md).
- The body: only the numbers (`numberOfStatements`, `numberOfConditionals`,
  `cyclomaticComplexity`) and the accesses, invocations and references it
  makes; there is no entity for a statement.
- Classes declared in the body are contained in the
  method (a `Method` is a [ContainerEntity](ContainerEntity.md): `types`).
- Signature: `signature` is a `String` holding the name of the method and
  the types of its parameters, as in the JLS signature (8.4.2); see
  [THasSignature](../traits/THasSignature.md).

## Hierarchy

- Superclass: [ContainerEntity](ContainerEntity.md).
- Traits: [TCanBeAbstract](../traits/TCanBeAbstract.md),
  [TCanBeClassSide](../traits/TCanBeClassSide.md),
  [TCanBeFinal](../traits/TCanBeFinal.md),
  [TCanBeSynchronized](../traits/TCanBeSynchronized.md),
  [THasKind](../traits/THasKind.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImportable](../traits/TImportable.md),
  [TMethod](../traits/TMethod.md),
  [TWithComments](../traits/TWithComments.md),
  [TWithExceptions](../traits/TWithExceptions.md).
- Subclasses: [Initializer](Initializer.md), [ParametricMethod](ParametricMethod.md).

## Properties

Properties `Method` declares itself, from no trait:

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| clientBehaviours | Method | many | | yes | | All behaviours that depend on the receiver. |
| fanIn | Number | one | | yes | | No Famix comment. |
| fanOut | Number | one | | yes | | No Famix comment. |
| invokedMethods | Method | many | | yes | | The methods invoked by the receiver. |
| invokingMethods | Method | many | | yes | | The methods invoking the receiver. |
| isConstructor | Boolean | one | | yes | | Is the method a constructor for its class? |
| isDead | Boolean | one | | yes | | No Famix comment. |
| isDefault | Boolean | one | | yes | | True if the method has the default modifier. This means it is a method from an interface with a default implementation. |
| isImplementing | Boolean | one | | yes | | The method is implementing a method defined in an interface. |
| isInitializer | Boolean | one | | yes | | No Famix comment. |
| isJUnit4Test | Boolean | one | | yes | | True if the method is considered as a JUnit 4 Java test. |
| isOverridden | Boolean | one | | yes | | The method is overridden in a subclass. |
| isOverriding | Boolean | one | | yes | | The method is overriding a method defined in a superclass. |
| isRoot | Boolean | one | | yes | | No Famix comment. |
| numberOfAccesses | Number | one | | yes | | The number of accesses from a method. |
| numberOfConditionals | Number | one | | | | The number of conditionals in a method. |
| numberOfContainedEntities | Number | one | | yes | | No Famix comment. |
| numberOfDeadChildren | Number | one | | yes | | No Famix comment. |
| numberOfExternalClients | Number | one | | yes | | No Famix comment. |
| numberOfExternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInternalClients | Number | one | | yes | | No Famix comment. |
| numberOfInternalProviders | Number | one | | yes | | No Famix comment. |
| numberOfInvokedMethods | Number | one | | yes | | Number of invoked methods. |
| providerBehaviours | Method | many | | yes | | All behaviours that the receiver depends on. |

## Inherited properties

From [TMethod](../traits/TMethod.md): `parentType` (one `TWithMethods`,
container, opposite `methods`: the type declaring the method).

From [THasSignature](../traits/THasSignature.md): `signature`.

From [TInvocable](../traits/TInvocable.md): `incomingInvocations` (many
`TInvocation`, opposite `candidates`, derived).

From [TWithParameters](../traits/TWithParameters.md): `parameters` (many
`TParameter`, opposite `parentBehaviouralEntity`, derived),
`numberOfParameters`.

From [TWithLocalVariables](../traits/TWithLocalVariables.md): `localVariables`
(many `TLocalVariable`, opposite `parentBehaviouralEntity`, derived).

From [TWithImplicitVariables](../traits/TWithImplicitVariables.md):
`implicitVariables` (many `TImplicitVariable`, opposite
`parentBehaviouralEntity`, derived).

From [TWithStatements](../traits/TWithStatements.md): `numberOfStatements`
(declared derived by the trait, not derived on `Method`); and through it
from [TWithAccesses](../traits/TWithAccesses.md): `accesses` (many `TAccess`,
opposite `accessor`, derived); from
[TWithInvocations](../traits/TWithInvocations.md): `outgoingInvocations`
(many `TInvocation`, opposite `sender`, derived),
`numberOfOutgoingInvocations`; from
[TWithReferences](../traits/TWithReferences.md): `outgoingReferences` (many
`TReference`, opposite `referencer`, derived); from
[TCanBeStub](../traits/TCanBeStub.md): `isStub`.

From [TWithExceptions](../traits/TWithExceptions.md): `thrownExceptions`,
`caughtExceptions`, `declaredExceptions` (many `TThrowable`, opposites
`throwingEntities`, `catchingEntities`, `declaringEntities`).

From [TMethodMetrics](../traits/TMethodMetrics.md): `cyclomaticComplexity` (The number of
linear-independent paths through a method), `hierarchyNestingLevel` (The
nesting level in the hierarchy), `numberOfAnnotationInstances`.

From [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `TEntityTyping`, opposite
`typedEntity`: the association to the declared type).

From [TCanBeAbstract](../traits/TCanBeAbstract.md): `isAbstract`; from
[TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide`; from
[TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`; from
[TCanBeSynchronized](../traits/TCanBeSynchronized.md): `isSynchronized`.

From [THasKind](../traits/THasKind.md): `kind`, `isConstant`, `isGetter`,
`isSetter`.

From [THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TImportable](../traits/TImportable.md): `incomingImports` (many
`TImport`, opposite `importedEntity`, derived).

From [TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`.

From [TNamedEntity](../traits/TNamedEntity.md): `name`. From
[TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`.

From [ContainerEntity](ContainerEntity.md): `types`, `numberOfClasses`,
`definedAnnotationTypes`. From [NamedEntity](NamedEntity.md):
`annotationInstances` and `numberOfAnnotationInstances` (also provided by
`TMethodMetrics`). From [SourcedEntity](SourcedEntity.md):
`numberOfJavaNullChecks`.

## Open questions

None.
