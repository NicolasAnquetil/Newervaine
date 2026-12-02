# AnnotationType

## Purpose

The type of an annotation. In Java an annotation has an explicit type. An
`AnnotationType` can have a container in which it resides.

## In Java

An annotation interface declaration (JLS 9.6, `@interface`), also called
annotation type.

```java
package p;
@Retention(RetentionPolicy.RUNTIME)     // meta-annotation: an annotation on an annotation interface (JLS 9.6.4)
@Target(ElementType.METHOD)
public @interface MyAnno {              // AnnotationType MyAnno, parentPackage p
    int id();                           // element (JLS 9.6.1): AnnotationTypeAttribute
    String synopsis();
    String engineer() default "[unassigned]";   // element with a default value (JLS 9.6.2)
}
```

What the metamodel offers:

- Elements (JLS 9.6.1): the Famix comment of
  [TAnnotationTypeAttribute](../traits/TAnnotationTypeAttribute.md) calls the
  elements of its example (`id`, `synopsis`, `engineer`, `date`)
  [AnnotationTypeAttribute](AnnotationTypeAttribute.md)s. They are the
  `attributes` of the annotation type ([TWithAttributes](../traits/TWithAttributes.md));
  `AnnotationTypeAttribute.parentAnnotationType` is the alias of `parentType`.
  Being a [Type](Type.md), an `AnnotationType` also has `methods`
  ([TWithMethods](../traits/TWithMethods.md)).
- Default values (JLS 9.6.2): there is no property for the default value of an
  element, on `AnnotationType` or on `AnnotationTypeAttribute`.
- Uses of the annotation type: `instances`, the
  [AnnotationInstance](AnnotationInstance.md)s whose `annotationType` it is.
  Famix adds the methods `annotatedEntities` (the `annotatedEntity` of each
  instance) and `annotatedEntitiesGroup`; they are not properties.
- Container: `annotationTypesContainer`, a
  [TWithAnnotationTypes](../traits/TWithAnnotationTypes.md), that is a
  [ContainerEntity](ContainerEntity.md): a [Package](Package.md), a type
  (member annotation interface, JLS 9.6) or a [Method](Method.md). It also has
  `parentPackage` ([TPackageable](../traits/TPackageable.md)) and
  `typeContainer` (from [Type](Type.md)); Famix overrides `typeContainer` to
  answer, and set, `annotationTypesContainer`.
- Modifiers: `visibility` ([THasVisibility](../traits/THasVisibility.md)).
  The metamodel has no `isFinal` or `isAbstract` on it.
- Meta-annotations (`@Retention`, `@Target`, JLS 9.6.4): an `AnnotationType`
  is a [NamedEntity](NamedEntity.md), so it carries `annotationInstances` like
  any other declaration. The metamodel has no property for the retention
  policy or the targets of an annotation type.
- `isStub` (from [TCanBeStub](../traits/TCanBeStub.md)) is available, as on
  every `Type`.
- The metamodel also gives it inheritance (`superInheritances`,
  `subInheritances`) and implementations (`implementations`), like an
  [Interface](Interface.md).

## Hierarchy

- Superclass: [Type](Type.md).
- Traits: [TAnnotationType](../traits/TAnnotationType.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TImplementable](../traits/TImplementable.md),
  [TPackageable](../traits/TPackageable.md), [TTypeArgument](../traits/TTypeArgument.md),
  [TWithAttributes](../traits/TWithAttributes.md),
  [TWithComments](../traits/TWithComments.md),
  [TWithInheritances](../traits/TWithInheritances.md).
- Subclasses: none.

## Properties

Properties `AnnotationType` declares itself, with no trait: none. All of its
properties come from [Type](Type.md) or traits.

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|

## Inherited properties

From [TAnnotationType](../traits/TAnnotationType.md):
`annotationTypesContainer` (one `TWithAnnotationTypes`, container, opposite
`definedAnnotationTypes`: the container in which the annotation type resides),
`instances` (many `TAnnotationInstance`, opposite `annotationType`, derived:
annotations of this type).

From [Type](Type.md): `isInnerClass`, the metric properties it redeclares
(`fanIn`, `fanOut`, `isDead`, `isRoot`, `numberOfContainedEntities`,
`numberOfDeadChildren`, `numberOfExternalClients`,
`numberOfExternalProviders`, `numberOfInternalClients`,
`numberOfInternalProviders`), and what `Type` inherits: from
[TType](../traits/TType.md) `typeContainer` (container) and `incomingTypings`;
from [TReferenceable](../traits/TReferenceable.md) `incomingReferences`; from
[TBound](../traits/TBound.md) `lowerBoundedWildcards`, `upperBoundedWildcards`; from
[TNamedEntity](../traits/TNamedEntity.md) and
[TCanBeStub](../traits/TCanBeStub.md) `name`, `isStub`; from
[TSourceEntity](../traits/TSourceEntity.md) `sourceAnchor`,
`numberOfLinesOfCode`, `numberOfLinesOfCodeWithMoreThanOneCharacter`,
`sourceText`; from [TWithMethods](../traits/TWithMethods.md) `methods`,
`numberOfAbstractMethods`, `numberOfMethods`, `tightClassCohesion`,
`weightedMethodCount`; from [ContainerEntity](ContainerEntity.md) `types`,
`numberOfClasses`, `definedAnnotationTypes`; from
[NamedEntity](NamedEntity.md) `annotationInstances` (the annotations on the
annotation type itself) and `numberOfAnnotationInstances`; from
[SourcedEntity](SourcedEntity.md) `numberOfJavaNullChecks`.

From [THasVisibility](../traits/THasVisibility.md): `visibility`, `isPublic`,
`isPrivate`, `isProtected`, `isPackageVisibility`.

From [TPackageable](../traits/TPackageable.md): `parentPackage` (one
`TPackage`, container, opposite `childEntities`).

From [TWithComments](../traits/TWithComments.md): `comments`, `hasComments`,
`numberOfComments`.

From [TImplementable](../traits/TImplementable.md): `implementations` (many
`TImplementation`, opposite `interface`, derived).

From [TWithAttributes](../traits/TWithAttributes.md): `attributes` (many
`TAttribute`, opposite `parentType`, derived), `numberOfAttributes`.

From [TWithInheritances](../traits/TWithInheritances.md):
`superInheritances`, `subInheritances`, `hierarchyNestingLevel`,
`numberOfDirectSubclasses`, `numberOfSubclasses`, `subclassHierarchyDepth`.

From [TTypeArgument](../traits/TTypeArgument.md): `outgoingConcretizations` (many
[TConcretization](../traits/TConcretization.md), opposite `typeArgument`, derived).

## Open questions

None.
