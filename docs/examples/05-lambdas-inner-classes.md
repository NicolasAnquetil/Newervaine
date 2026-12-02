# Example 5: lambdas and inner classes

Exercises: static nested class, inner class accessing a field of the outer class, local class, anonymous
class, lambda expression (the metamodel has no lambda entity), local variables, `void` methods.
Most of what is below the first two classes is a gap: the docs say what is missing, not what to build.

## Program

File `ui/Outer.java`:

```java
package ui;

public class Outer {
    private int total;

    static class Nested { }

    class Inner {
        void bump() {
            total = total + 1;
        }
    }

    void run() {
        class Local { }
        Runnable r = () -> total = 0;
        Runnable a = new Runnable() {
            public void run() { }
        };
        r.run();
    }
}
```

## Expected FamixJava model

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (G1); `encoding` is not written (G4); associations carry no anchor (G2); packages carry no anchor (G3); one entity per type (G5); no SourceLanguage entity (G6); stub properties limited to what the use shows (G7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`ui` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Interface](../entities/Interface.md) | name=`Runnable`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: G14 |
| T3 | (entity class not named by the docs) | name=`void`; entity type and isStub: G29 |
| T4 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Outer`; visibility=`public`; parentPackage=P1 (ui); typeContainer=P1 (ui); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T5 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`Nested`; visibility=`package`; isClassSide=true; typeContainer=T4 (Outer); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T6 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Inner`; visibility=`package`; typeContainer=T4 (Outer); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`total`; visibility=`private`; parentType=T4 (Outer) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`bump`; signature=`bump()`; visibility=`package`; parentType=T6 (Outer.Inner); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; visibility=`package`; parentType=T4 (Outer); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S7; name=`Local`; visibility=`package`; typeContainer=M2 (Outer.run()) (the method containing the declaration); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S8; name: G38; typeContainer=M2 (Outer.run()); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S9; name=`run`; signature=`run()`; visibility=`public`; parentType=T8 (anonymous Runnable); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Method](../entities/Method.md) | name=`run`; signature=`run()`; isStub=true; parentType=T1 (Runnable) |
| V2 | [LocalVariable](../entities/LocalVariable.md) | sourceAnchor=S10; name=`r`; parentBehaviouralEntity=M2 (Outer.run()) |
| V3 | [LocalVariable](../entities/LocalVariable.md) | sourceAnchor=S11; name=`a`; parentBehaviouralEntity=M2 (Outer.run()) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V1 (total); declaredType=T2 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M1 (Inner.bump()); declaredType=T3 (void) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (Outer.run()); declaredType=T3 (void) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M3 (Anon.run()); declaredType=T3 (void) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V2 (r); declaredType=T1 (Runnable) |
| E6 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V3 (a); declaredType=T1 (Runnable) |
| X1 | [Access](../entities/Access.md) | accessor=M1 (Inner.bump()); candidates=[V1 (total)]; isWrite=true |
| X2 | [Access](../entities/Access.md) | accessor=M1 (Inner.bump()); candidates=[V1 (total)] |
| X3 | [Access](../entities/Access.md) | accessor=M2 (Outer.run()); candidates=[V1 (total)]; isWrite=true; accessor of the write in the lambda body: G39 |
| X4 | [Access](../entities/Access.md) | accessor=M2 (Outer.run()); candidates=[V2 (r)] |
| I1 | [Invocation](../entities/Invocation.md) | sender=M2 (Outer.run()); receiver=V2 (r); signature=`run()`; candidates=[M4 (Runnable.run()), M3 (Anon.run())]; candidates: G41 |
| I2 | [Invocation](../entities/Invocation.md) | sender=M2 (Outer.run()); receiver: G31; signature=`Runnable()` (format: G15); candidates: G42 |
| L1 | [Implementation](../entities/Implementation.md) | implementingClass=T8 (anonymous Runnable); interface=T1 (Runnable); written: G43 |

### Source anchors

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T4 (Outer) | `ui/Outer.java` | 14 | 361 |
| S2 | T5 (Outer.Nested) | `ui/Outer.java` | 63 | 85 |
| S3 | T6 (Outer.Inner) | `ui/Outer.java` | 92 | 173 |
| S4 | V1 (total) | `ui/Outer.java` | 39 | 56 |
| S5 | M1 (Inner.bump()) | `ui/Outer.java` | 114 | 167 |
| S6 | M2 (Outer.run()) | `ui/Outer.java` | 180 | 359 |
| S7 | T7 (Local) | `ui/Outer.java` | 201 | 215 |
| S8 | T8 (anonymous Runnable) | `ui/Outer.java` | 276 | 335 |
| S9 | M3 (Anon.run()) | `ui/Outer.java` | 305 | 325 |
| S10 | V2 (r) | `ui/Outer.java` | 225 | 252 |
| S11 | V3 (a) | `ui/Outer.java` | 263 | 335 |

Totals: 18 entities (without anchors), 13 associations, 11 source anchors.

## Unsettled

- [metrics](../metrics.md): stored metric `numberOfLinesOfCode` (what it counts is an open question); it is left out of every entity row, and shown as a marker only on Class and Method rows
- [metrics](../metrics.md): stored metrics `numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`, `cyclomaticComplexity` (what they count is an open question); they are left out of every Method row

## Gaps found

Gaps hit by this example (descriptions and missing pages: [README](README.md#gaps-found-by-the-examples)): G1, G2, G3, G4, G5, G6, G7, G8, G12, G13, G14, G15, G17, G29, G31, G37, G38, G39, G40, G41, G42, G43.
