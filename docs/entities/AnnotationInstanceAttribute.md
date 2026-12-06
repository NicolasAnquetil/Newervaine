# AnnotationInstanceAttribute

## Purpose

The actual value of an attribute in an annotation instance.

## In Java

An element-value pair of an annotation (JLS 9.7.1). In the following
annotation, `timeout` is an annotation instance attribute.

```java
@Test(timeout = 500)          // AnnotationInstance of Test, one AnnotationInstanceAttribute (timeout, value 500)
void t() { }
```

What the metamodel offers:

- The annotation it belongs to: `parentAnnotationInstance` (container).
- The element it gives a value to: `annotationTypeAttribute`, the
  [AnnotationTypeAttribute](AnnotationTypeAttribute.md) of the annotation
  type. Famix defines the method `name` as the name of that element.
- The value: `value`, one property declared as `String` in the metamodel
  (Famix declares it `Object`; its comment is: Actual value of the attribute
  used in an annotation; its default value is nil).
- Nested annotations, arrays, enum constants and class literals as element
  values (JLS 9.7.1): `value` is the only property for a value. The
  metamodel has no relation from an `AnnotationInstanceAttribute` to an
  [AnnotationInstance](AnnotationInstance.md), an [EnumValue](EnumValue.md) or
  a [Type](Type.md), and no collection of values.
- A nested annotation as an element value (`@A(b = @B)`) is not represented
  in a model (decision on #18).
- The single-element form `@A(5)` (JLS 9.7.3) has no name for the element in
  the source; the metamodel does not distinguish it from the normal form.
- `value` holds the source text of a literal, quotes kept: `500`, `"abc"`,
  `'c'` (decision on #18).
- Its `sourceAnchor` covers the element-value pair, `timeout = 500`
  (decision on #18).

## Hierarchy

- Superclass: [SourcedEntity](SourcedEntity.md).
- Traits: [TAnnotationInstanceAttribute](../traits/TAnnotationInstanceAttribute.md).
- Subclasses: none.

## Properties

Properties `AnnotationInstanceAttribute` declares itself, from no trait (10):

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

From [TAnnotationInstanceAttribute](../traits/TAnnotationInstanceAttribute.md):
`annotationTypeAttribute` (one `TAnnotationTypeAttribute`, opposite
`annotationAttributeInstances`), `parentAnnotationInstance` (one
`TAnnotationInstance`, container, opposite `attributes`), `value`.

From [TSourceEntity](../traits/TSourceEntity.md), through
[SourcedEntity](SourcedEntity.md): `sourceAnchor`, `numberOfLinesOfCode`,
`numberOfLinesOfCodeWithMoreThanOneCharacter`, `sourceText`. From
`SourcedEntity` (no trait): `numberOfJavaNullChecks` (derived).

## Open questions

- What does `value` hold, and in which format, for an element value that is
  an array, an enum constant or a class literal?
