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

Conventions: see [README](README.md). References between rows are `id (name)`. The model follows the decisions on #18, stated on the entity and trait pages (anchors: [IndexedFileAnchor](../entities/IndexedFileAnchor.md); stubs: [TCanBeStub](../traits/TCanBeStub.md); metrics: [metrics](../metrics.md)).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`shop` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub=true |
| T3 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Counter`; visibility=`public`; parentPackage=P1 (shop); typeContainer=P1 (shop); numberOfLinesOfCode=17 |
| T4 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S2; name=`count`; visibility=`private`; parentType=T3 (Counter) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S3; name=`label`; visibility=`private`; isFinal=true; parentType=T3 (Counter) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S4; name=`Counter`; signature=`Counter(String)`; visibility=`public`; parentType=T3 (Counter); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`next`; signature=`next()`; visibility=`public`; parentType=T3 (Counter); numberOfLinesOfCode=4; cyclomaticComplexity=1; numberOfStatements=2 |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`describe`; signature=`describe()`; visibility=`public`; parentType=T3 (Counter); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M4 | [Initializer](../entities/Initializer.md) | name=`<Initializer>`; signature=`<Initializer>()`; parentType=T3 (Counter) (no anchor, visibility or typing) |
| M5 | [Method](../entities/Method.md) | name=`trim`; signature=`trim()`; isStub=true; parentType=T1 (String) |
| V3 | [Parameter](../entities/Parameter.md) | sourceAnchor=S7; name=`label`; parentBehaviouralEntity=M1 (Counter(String)) |
| V4 | [ImplicitVariable](../entities/ImplicitVariable.md) | sourceAnchor=S8; name=`this`; parentBehaviouralEntity=M1 (Counter(String)) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S9; typedEntity=V1 (count); declaredType=T2 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S10; typedEntity=V2 (label); declaredType=T1 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S11; typedEntity=V3 (label); declaredType=T1 (String) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S12; typedEntity=M2 (next()); declaredType=T2 (int) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S13; typedEntity=M3 (describe()); declaredType=T1 (String) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T3 (Counter); superclass=T4 (Object) (implicit: no anchor) |
| X1 | [Access](../entities/Access.md) | sourceAnchor=S14; accessor=M4 (`Counter.<Initializer>()`); candidates=[V1 (count)]; isWrite=true (field initializer) |
| X2 | [Access](../entities/Access.md) | sourceAnchor=S15; accessor=M1 (Counter(String)); candidates=[V2 (label)]; isWrite=true |
| X3 | [Access](../entities/Access.md) | sourceAnchor=S16; accessor=M1 (Counter(String)); candidates=[V3 (label)] |
| X4 | [Access](../entities/Access.md) | sourceAnchor=S17; accessor=M1 (Counter(String)); candidates=[V4 (this)] |
| X5 | [Access](../entities/Access.md) | sourceAnchor=S18; accessor=M2 (next()); candidates=[V1 (count)]; isWrite=true |
| X6 | [Access](../entities/Access.md) | sourceAnchor=S19; accessor=M2 (next()); candidates=[V1 (count)] |
| X7 | [Access](../entities/Access.md) | sourceAnchor=S20; accessor=M2 (next()); candidates=[V1 (count)] |
| X8 | [Access](../entities/Access.md) | sourceAnchor=S21; accessor=M3 (describe()); candidates=[V2 (label)] |
| I1 | [Invocation](../entities/Invocation.md) | sourceAnchor=S22; sender=M3 (describe()); receiver=V2 (label); signature=`trim()`; candidates=[M5 (trim())] |

### Source anchors

Every anchor has `encoding` `UTF-8`.

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T3 (Counter) | `shop/Counter.java` | 16 | 315 |
| S2 | V1 (count) | `shop/Counter.java` | 43 | 64 |
| S3 | V2 (label) | `shop/Counter.java` | 70 | 96 |
| S4 | M1 (Counter(String)) | `shop/Counter.java` | 103 | 166 |
| S5 | M2 (next()) | `shop/Counter.java` | 173 | 246 |
| S6 | M3 (describe()) | `shop/Counter.java` | 253 | 313 |
| S7 | V3 (label) | `shop/Counter.java` | 118 | 129 |
| S8 | V4 (this), first occurrence | `shop/Counter.java` | 142 | 145 |
| S9 | E1 | `shop/Counter.java` | 51 | 53 |
| S10 | E2 | `shop/Counter.java` | 84 | 89 |
| S11 | E3 | `shop/Counter.java` | 118 | 123 |
| S12 | E4 | `shop/Counter.java` | 180 | 182 |
| S13 | E5 | `shop/Counter.java` | 260 | 265 |
| S14 | X1 | `shop/Counter.java` | 55 | 59 |
| S15 | X2 | `shop/Counter.java` | 147 | 151 |
| S16 | X3 | `shop/Counter.java` | 155 | 159 |
| S17 | X4 | `shop/Counter.java` | 142 | 145 |
| S18 | X5 | `shop/Counter.java` | 201 | 205 |
| S19 | X6 | `shop/Counter.java` | 209 | 213 |
| S20 | X7 | `shop/Counter.java` | 235 | 239 |
| S21 | X8 | `shop/Counter.java` | 295 | 299 |
| S22 | I1 | `shop/Counter.java` | 295 | 306 |

Totals: 16 entities (without anchors), 15 associations, 22 source anchors.

## Unsettled

None.
