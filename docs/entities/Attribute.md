# Attribute

## Purpose

A field of a class-like type: a variable declared directly in the body of a
class, interface, enum or annotation type, owned by that type
(`parentType`). It has a name, a declared type (`typing`), modifiers
(`static`, `final`, `transient`, `volatile`, visibility), comments, and is the
target of `Access` associations from methods. Famix class comment: none on
`FamixJavaAttribute`; the meaning comes from `FamixTAttribute` ("a field of a
class").

## Hierarchy

- Superclass: `Variable` (a `NamedEntity`, a `SourcedEntity`).
- Direct traits: [TAttribute](../traits/TAttribute.md),
  [TCanBeClassSide](../traits/TCanBeClassSide.md),
  [TCanBeFinal](../traits/TCanBeFinal.md),
  [TCanBeTransient](../traits/TCanBeTransient.md),
  [TCanBeVolatile](../traits/TCanBeVolatile.md),
  [THasVisibility](../traits/THasVisibility.md),
  [TWithComments](../traits/TWithComments.md).
- Subclasses: none.
- Sibling `Variable` entities that are not attributes: `EnumValue`,
  `LocalVariable`, `Parameter`, `ImplicitVariable`, `UnknownVariable`,
  `AnnotationTypeAttribute`.

## Properties

Properties `Attribute` declares itself, with no trait (all metrics, all
derived; a parser does not set them):

| name | type | mult. | opposite | derived | container | meaning |
|---|---|---|---|---|---|---|
| fanIn | Number | one | | yes | | Number of incoming dependencies (metric). |
| fanOut | Number | one | | yes | | Number of outgoing dependencies (metric). |
| isDead | Boolean | one | | yes | | Dead entity; for an attribute (TAttribute): accessed only by its own accessors, and those are never called. |
| isRoot | Boolean | one | | yes | | Root of the containment tree (metric). |
| numberOfContainedEntities | Number | one | | yes | | Metric. |
| numberOfDeadChildren | Number | one | | yes | | Metric. |
| numberOfExternalClients | Number | one | | yes | | Metric. |
| numberOfExternalProviders | Number | one | | yes | | Metric. |
| numberOfInternalClients | Number | one | | yes | | Metric. |
| numberOfInternalProviders | Number | one | | yes | | Metric. |

## Inherited properties

From [TAttribute](../traits/TAttribute.md):
`parentType` (one, container, opposite `attributes`: the declaring type),
`hierarchyNestingLevel` (derived metric).

From [TStructuralEntity](../traits/TStructuralEntity.md) (via
[TTypedEntity](../traits/TTypedEntity.md), [TNamedEntity](../traits/TNamedEntity.md),
[TAccessible](../traits/TAccessible.md), [TCanBeStub](../traits/TCanBeStub.md),
[TSourceEntity](../traits/TSourceEntity.md)):

- [TTypedEntity](../traits/TTypedEntity.md): `typing` (one `EntityTyping`, opposite `typedEntity`: the declared type).
- [TNamedEntity](../traits/TNamedEntity.md): `name` (basic name, not qualified).
- [TAccessible](../traits/TAccessible.md): `incomingAccesses` (many `Access`, opposite `candidates`); derived: `accessors`, `numberOfAccesses`, `numberOfAccessingClasses`, `numberOfAccessingMethods`, `numberOfGlobalAccesses`, `numberOfLocalAccesses`.
- [TCanBeStub](../traits/TCanBeStub.md): `isStub`.
- [TSourceEntity](../traits/TSourceEntity.md): `sourceAnchor` (opposite `element`, flagged derived), `numberOfLinesOfCode`, derived `numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`.

From the other direct traits:

- [TCanBeClassSide](../traits/TCanBeClassSide.md): `isClassSide` (declared static).
- [TCanBeFinal](../traits/TCanBeFinal.md): `isFinal`.
- [TCanBeTransient](../traits/TCanBeTransient.md): `isTransient`.
- [TCanBeVolatile](../traits/TCanBeVolatile.md): `isVolatile`.
- [THasVisibility](../traits/THasVisibility.md): `visibility` (String); derived `isPublic`, `isProtected`, `isPrivate`, `isPackageVisibility`.
- [TWithComments](../traits/TWithComments.md): `comments` (many `Comment`, opposite `commentedEntity`, derived), derived `hasComments`, `numberOfComments`.

From superclasses, via their traits:

- [TWithAnnotationInstances](../traits/TWithAnnotationInstances.md) (`NamedEntity`): `annotationInstances` (many, opposite `annotatedEntity`, derived), derived `numberOfAnnotationInstances`.
- [TInvocationsReceiver](../traits/TInvocationsReceiver.md) (`Variable`): `receivingInvocations` (many `Invocation`, opposite `receiver`, derived).
- `SourcedEntity` (no trait): `numberOfJavaNullChecks` (derived metric).

## Produced by

Each field declarator of a field declaration (JLS 8.3) in a class, enum,
interface or annotation type body gives one `Attribute`:

```java
class A {
    private int count;                 // Attribute count, visibility private, typing int
    static final String NAME = "a";    // isClassSide = true, isFinal = true
    transient Object cache;            // isTransient = true
    volatile boolean ready;            // isVolatile = true
    int a, b;                          // two Attributes, a and b, each typed int
    int[] x, y[];                      // x : int[], y : int[][] (declarator brackets belong to the type)
    List<String> names;                // typing refers to a parametric type
    /** Javadoc. */ char c;           // comment attached through comments
}
interface I { int MAX = 10; }          // Attribute MAX: implicitly public static final (JLS 9.3)
enum E { ONE; int weight; }            // weight is an Attribute of E; ONE is not
@interface Ann { int LIMIT = 3; }      // constant of an annotation type: Attribute (JLS 9.6)
```

Result for each: `name`, `parentType` = the declaring type, `typing`,
`isClassSide` (static), `isFinal`, `isTransient`, `isVolatile`, `visibility`,
`comments`, `annotationInstances`, `sourceAnchor`.

## Not produced by

- Enum constants (`ONE` in `enum E { ONE }`): `EnumValue`.
- Annotation type elements (`int value();`): `AnnotationTypeAttribute`.
- Attributes of an annotation instance (`@A(x = 1)`): `AnnotationInstanceAttribute`.
- Local variables, including `for` and `try`-with-resources variables and pattern bindings: `LocalVariable`.
- Method, constructor, lambda and catch parameters: `Parameter`.
- `this`, `super`, array `length`: `ImplicitVariable` (where the metamodel uses it).
- A field of a library class that is only referenced, never declared in the sources: not an `Attribute` of an analysed type unless modelled as a stub (see Open questions).

## Parser rules

- Create one `Attribute` per declarator; `int a, b;` shares modifiers, type
  base, comments and annotations between both.
- Set `name`, `parentType` (the container side; `parentType.attributes` is
  its derived opposite and must contain the attribute), and `typing`
  (an `EntityTyping` whose `typedEntity` is the attribute: both sides must agree).
- Set `isClassSide`, `isFinal`, `isTransient`, `isVolatile` from the modifiers;
  default for each is `false`. Implicit modifiers (interface and annotation-type
  fields are `static final` and public) must be applied.
- Set `visibility` from `public` / `protected` / `private` / none; the `isPublic`...
  properties derive from it.
- Every read or write of the field in the code is an `Access` whose
  `candidates` contain the attribute (opposite `incomingAccesses`).
- `isStub` defaults to `false`; set it only for an attribute standing for a
  field whose declaration is not in the analysed sources.
- Do not set derived properties (metrics, `hasComments`, `isDead`...).

## Open questions

1. `visibility` is a String with no value list in the sources. Which strings
   (`public`, `protected`, `private`, and for package-private: nil, `package`?)
   must the parser write?
2. Source anchor of `int a, b;`: one anchor per declarator, or the whole
   declaration (shared)? Same for comments and `sourceText`.
3. Record components (JLS 8.10, `record P(int x, int y) {}`): each implies a
   private final field plus an accessor. The metamodel has no record entity.
   Should the parser create an `Attribute` per component, and in which parent
   (`Class`)? Records are not yet settled.
4. Fields of anonymous classes and local classes: which entity is `parentType`
   and how are they named (affects `mooseName`)?
5. Fields of a `ParametricClass` / `ParametricInterface` (generic type):
   attached to the parametric entity (it has `attributes` too, per
   `metamodel.md`) or to a generic/concrete counterpart?
6. When must a stub `Attribute` be created (a field accessed but whose
   declaring type is outside the sources), and with which `parentType`
   (a stub type)?
7. `sourceAnchor` is flagged derived on the entity while `SourceAnchor.element`
   is the stored side: the parser must still create the anchor. Confirm.
8. The initialiser expression of a field (`= expr`) has no property on
   `Attribute`: accesses and invocations inside it need an owner (the
   metamodel has `Initializer` for initialiser blocks). Which entity owns
   them for a field initialiser?
