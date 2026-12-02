# Example 1: a basic class

Exercises: package, class, fields (one with an initializer, one `final`), constructor, methods,
parameters, `this`, reads and writes of fields, an invocation on a library class, stubs, primitive and
library types, typings. The programs of the examples contain no comment, so no model has a Comment entity.

## Program

File `shop/Counter.java`:

```java
package shop;

public class Counter {
    private int count = 0;
    private final String label;

    public Counter(String label) {
        this.label = label;
    }

    public int next() {
        count = count + 1;
        return count;
    }

    public String describe() {
        return label.trim();
    }
}
```

## Expected FamixJava model

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (G1); `encoding` is not written (G4); associations carry no anchor (G2); packages carry no anchor (G3); one entity per type (G5); no SourceLanguage entity (G6); stub properties limited to what the use shows (G7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`shop` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: G14 |
| T3 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Counter`; visibility=`public`; parentPackage=P1 (shop); typeContainer=P1 (shop); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S2; name=`count`; visibility=`private`; parentType=T3 (Counter) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S3; name=`label`; visibility=`private`; isFinal=true; parentType=T3 (Counter) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S4; name=`Counter`; signature=`Counter(String)` (format: G15); visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`next`; signature=`next()`; visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`describe`; signature=`describe()`; visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Initializer](../entities/Initializer.md) | name=`<Initializer>`; parentType=T3 (Counter); signature, visibility, typing: G16 |
| M5 | [Method](../entities/Method.md) | name=`trim`; signature=`trim()`; isStub=true; parentType=T1 (String) |
| V3 | [Parameter](../entities/Parameter.md) | sourceAnchor=S7; name=`label`; parentBehaviouralEntity=M1 (Counter(String)) |
| V4 | [ImplicitVariable](../entities/ImplicitVariable.md) | name=`this`; parentBehaviouralEntity=M1 (Counter(String)) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V1 (count); declaredType=T2 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V2 (label); declaredType=T1 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V3 (label); declaredType=T1 (String) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (next()); declaredType=T2 (int) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M3 (describe()); declaredType=T1 (String) |
| X1 | [Access](../entities/Access.md) | accessor=M1 (Counter(String)); candidates=[V2 (label)]; isWrite=true |
| X2 | [Access](../entities/Access.md) | accessor=M1 (Counter(String)); candidates=[V3 (label)] |
| X3 | [Access](../entities/Access.md) | accessor=M2 (next()); candidates=[V1 (count)]; isWrite=true |
| X4 | [Access](../entities/Access.md) | accessor=M2 (next()); candidates=[V1 (count)] |
| X5 | [Access](../entities/Access.md) | accessor=M2 (next()); candidates=[V1 (count)] |
| X6 | [Access](../entities/Access.md) | accessor=M3 (describe()); candidates=[V2 (label)] |
| I1 | [Invocation](../entities/Invocation.md) | sender=M3 (describe()); receiver=V2 (label); signature=`trim()`; candidates=[M5 (trim())] |

### Source anchors

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T3 (Counter) | `shop/Counter.java` | 16 | 315 |
| S2 | V1 (count) | `shop/Counter.java` | 43 | 64 |
| S3 | V2 (label) | `shop/Counter.java` | 70 | 96 |
| S4 | M1 (Counter(String)) | `shop/Counter.java` | 103 | 166 |
| S5 | M2 (next()) | `shop/Counter.java` | 173 | 246 |
| S6 | M3 (describe()) | `shop/Counter.java` | 253 | 313 |
| S7 | V3 (label) | `shop/Counter.java` | 118 | 129 |

Totals: 15 entities (without anchors), 12 associations, 7 source anchors.

## Unsettled

- [metrics](../metrics.md): stored metric `numberOfLinesOfCode` (what it counts is an open question); it is left out of every entity row, and shown as a marker only on Class and Method rows
- [metrics](../metrics.md): stored metrics `numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`, `cyclomaticComplexity` (what they count is an open question); they are left out of every Method row

## Gaps found

Gaps hit by this example (descriptions and missing pages: [README](README.md#gaps-found-by-the-examples)): G1, G2, G3, G4, G5, G6, G7, G8, G9, G10, G11, G12, G13, G14, G15, G16.
