# Example 3: generics

Exercises: generic class with a bounded type parameter, generic method, a field typed by a type
parameter, an import, a use of a parameterized type (`List<T>`, `Box<Integer>`), stubs.
Every use of a parameterized type is UNSETTLED: see [Concretization](../entities/Concretization.md).

## Program

File `util/Box.java`:

```java
package util;

import java.util.List;

public class Box<T extends Number> {
    private T value;
    private List<T> items;

    public T get() {
        return value;
    }

    public <R> R pick(R other) {
        return other;
    }

    public int count() {
        return items.size();
    }
}

class IntBox extends Box<Integer> { }
```

## Expected FamixJava model

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (G1); `encoding` is not written (G4); associations carry no anchor (G2); packages carry no anchor (G3); one entity per type (G5); no SourceLanguage entity (G6); stub properties limited to what the use shows (G7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`util` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`Number`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T2 | [Class](../entities/Class.md) | name=`Integer`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); whether it exists at all (used only as the type argument of `Box<Integer>`): UNSETTLED: see [Concretization](../entities/Concretization.md) open question; entity kind: G12 |
| P4 | [Package](../entities/Package.md) | name=`util`; isStub=true; parentPackage=P2 (java) |
| T3 | [Interface](../entities/Interface.md) | name=`List`; isStub=true; parentPackage=P4 (util); typeContainer=P4 (util); type of the stub: G24; entity kind: G12 |
| T4 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: G14 |
| T5 | [ParametricClass](../entities/ParametricClass.md) | sourceAnchor=S1; name=`Box`; visibility=`public`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T6 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`IntBox`; visibility=`package`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T7 | [TypeParameter](../entities/TypeParameter.md) | sourceAnchor=S3; name=`T`; genericEntity=T5 (Box); upperBound=T1 (Number); typeContainer: G25 |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`value`; visibility=`private`; parentType=T5 (Box) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S5; name=`items`; visibility=`private`; parentType=T5 (Box) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`get`; signature=`get()`; visibility=`public`; kind: G26; parentType=T5 (Box); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [ParametricMethod](../entities/ParametricMethod.md) | sourceAnchor=S7; name=`pick`; signature=`pick(R)` (format: G15); visibility=`public`; parentType=T5 (Box); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [TypeParameter](../entities/TypeParameter.md) | sourceAnchor=S8; name=`R`; genericEntity=M2 (pick(R)) |
| V3 | [Parameter](../entities/Parameter.md) | sourceAnchor=S9; name=`other`; parentBehaviouralEntity=M2 (pick(R)) |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S10; name=`count`; signature=`count()`; visibility=`public`; parentType=T5 (Box); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Method](../entities/Method.md) | name=`size`; signature=`size()`; isStub=true; parentType=T3 (List) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V1 (value); declaredType=T7 (T) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V2 (items); UNSETTLED: association type (EntityTyping or ParametricEntityTyping), declaredType (the List stub?) and concretizations of `List<T>`: see [Concretization](../entities/Concretization.md) open question |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M1 (get()); declaredType=T7 (T) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (pick(R)); declaredType=T8 (R) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V3 (other); declaredType=T8 (R) |
| E6 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M3 (count()); declaredType=T4 (int) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T6 (IntBox); superclass=T5 (Box); UNSETTLED: Inheritance or ParametricInheritance, and its Concretization of `T` by `Integer`: see [Concretization](../entities/Concretization.md) open question |
| G1 | [Import](../entities/Import.md) | importingEntity=T5 (Box); importedEntity=T3 (List) |
| X1 | [Access](../entities/Access.md) | accessor=M1 (get()); candidates=[V1 (value)] |
| X2 | [Access](../entities/Access.md) | accessor=M2 (pick(R)); candidates=[V3 (other)] |
| X3 | [Access](../entities/Access.md) | accessor=M3 (count()); candidates=[V2 (items)] |
| I1 | [Invocation](../entities/Invocation.md) | sender=M3 (count()); receiver=V2 (items); signature=`size()`; candidates=[M4 (size())]; UNSETTLED: Invocation or ParametricInvocation (receiver typed `List<T>`): see [Concretization](../entities/Concretization.md) open question |

### Source anchors

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T5 (Box) | `util/Box.java` | 40 | 298 |
| S2 | T6 (IntBox) | `util/Box.java` | 301 | 337 |
| S3 | T7 (T) | `util/Box.java` | 57 | 72 |
| S4 | V1 (value) | `util/Box.java` | 81 | 96 |
| S5 | V2 (items) | `util/Box.java` | 102 | 123 |
| S6 | M1 (get()) | `util/Box.java` | 130 | 173 |
| S7 | M2 (pick(R)) | `util/Box.java` | 180 | 235 |
| S8 | T8 (R) | `util/Box.java` | 188 | 188 |
| S9 | V3 (other) | `util/Box.java` | 198 | 204 |
| S10 | M3 (count()) | `util/Box.java` | 242 | 296 |

Totals: 19 entities (without anchors), 12 associations, 10 source anchors.

## Unsettled

- [Concretization](../entities/Concretization.md): how a use of a parameterized type is represented (`List<T> items`, `extends Box<Integer>`, `items.size()` on a `List<T>`): which association (plain or Parametric*), and which Concretizations (typeArgument to typeParameter) it triggers. The rows marked UNSETTLED leave this out.
- [metrics](../metrics.md): stored metric `numberOfLinesOfCode` (what it counts is an open question); it is left out of every entity row, and shown as a marker only on Class and Method rows
- [metrics](../metrics.md): stored metrics `numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`, `cyclomaticComplexity` (what they count is an open question); they are left out of every Method row

## Gaps found

Gaps hit by this example (descriptions and missing pages: [README](README.md#gaps-found-by-the-examples)): G1, G2, G3, G4, G5, G6, G7, G8, G12, G13, G14, G15, G17, G24, G25, G26, G27, G28.
