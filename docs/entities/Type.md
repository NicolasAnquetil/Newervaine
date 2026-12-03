# Type

## Purpose

A generic entity representing a type. Its specializations stand for specific
kinds of types, the typical one being [Class](Class.md). A type is defined in
a container (a [ContainerEntity](ContainerEntity.md)), typically a
[Package](Package.md), but possibly a class (nested classes) or a method
(anonymous classes). A type can have multiple subtypes or supertypes,
modelled by [Inheritance](Inheritance.md) associations.

## In Java

A type declared by the program or used by it (JLS 4, 8, 9). `Type` is the
common superclass of the entities that stand for types: [Class](Class.md),
[Interface](Interface.md), [Enum](Enum.md), [PrimitiveType](PrimitiveType.md),
[AnnotationType](AnnotationType.md), [TypeParameter](TypeParameter.md), [Wildcard](Wildcard.md) and, through `Class`, [Exception](Exception.md) and
[ParametricClass](ParametricClass.md).

```java
package p;
class A {                         // top-level class (JLS 7.6), container: the Package p
    static class B { }            // static member class (JLS 8.5), container: the Class A
    class C { }                   // non-static member (inner) class (JLS 8.1.3)
    void m() {
        class D { }               // local class (JLS 14.3)
        Object o = new Object() { };  // anonymous class (JLS 15.9.5)
    }
}
```

In the JLS, an inner class excludes static member classes (JLS 8.1.3), while
Famix `isInnerClass` is true for any type whose container is not a package
(so for static member classes too).

What the metamodel offers about where a type lives: the container of a type
is its `typeContainer` (a [TWithTypes](../traits/TWithTypes.md), opposite `types`). `Class` and
`Interface` also have `parentPackage` (through `TPackageable`); `Enum` and
`PrimitiveType` do not. Famix says the
container is typically a package, but may also be a class (nested classes) or
a method (anonymous classes); [TWithTypes](../traits/TWithTypes.md) adds that, in Java, types can be
contained in a class or a method (inner classes, for example).

`isInnerClass` is true when the container exists and is not a package. Famix
also defines the method `isAnonymousClass` (not a property): true when the
type has a container and that container is a method, or the name consists
only of digits or matches `*_anonymous_*`.

`mooseNameOn:` (from `TType`): the container's mooseName, a dot, then the
name; `Class` overrides it to write `$` instead of the dot for an inner
class.

A model holds one entity per type (decision on #18): every use of a type
(typing, inheritance, reference...) points to that same entity, e.g. one
`String` for all the `String` typings.

A top-level type sets both `parentPackage` and `typeContainer` to its package
(decision on #18).

## Hierarchy

- Superclass: [ContainerEntity](ContainerEntity.md).
- Traits: [TType](../traits/TType.md), [TBound](../traits/TBound.md),
  [TWithMethods](../traits/TWithMethods.md).
- Subclasses: [Class](Class.md), [Interface](Interface.md),
  [Enum](Enum.md), [PrimitiveType](PrimitiveType.md), [AnnotationType](AnnotationType.md),
  [TypeParameter](TypeParameter.md), [Wildcard](Wildcard.md).

## Properties

Properties `Type` declares itself (all derived):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| isInnerClass | Boolean | one | | yes | | True if the type is considered an inner class, i.e. it is contained elsewhere than in a Java package: in a class, a method, an enum... |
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

From [TType](../traits/TType.md): `typeContainer` (one [TWithTypes](../traits/TWithTypes.md),
container, opposite `types`: the entity that declares this type),
`incomingTypings` (many `TEntityTyping`, opposite `declaredType`, derived).

From [TReferenceable](../traits/TReferenceable.md): `incomingReferences` (many `TReference`,
opposite `referredEntity`, derived).

From [TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md): `name`, `isStub`.

From [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite
`element`, derived), `numberOfLinesOfCode`, derived
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From [TBound](../traits/TBound.md): `lowerBoundedWildcards` (many
[TBounded](../traits/TBounded.md), opposite `lowerBound`, derived: wildcards lower bounded by this
bound), `upperBoundedWildcards` (many [TBounded](../traits/TBounded.md), opposite `upperBound`,
derived: wildcards upper bounded by this bound).

From [TWithMethods](../traits/TWithMethods.md): `methods` (many [TMethod](../traits/TMethod.md), opposite
`parentType`, derived: methods declared by this type),
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount` (derived).

From [ContainerEntity](ContainerEntity.md): `types`, `numberOfClasses`,
`definedAnnotationTypes`; from [NamedEntity](NamedEntity.md):
`annotationInstances`, `numberOfAnnotationInstances`; from
[SourcedEntity](SourcedEntity.md): `numberOfJavaNullChecks` (derived metric).

## Open questions

None.
