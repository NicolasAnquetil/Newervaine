# Example 5: lambdas and inner classes

Exercises: static nested class, inner class accessing a field of the outer class, local class, anonymous
class, lambda expression (the metamodel has no lambda entity), local variables, `void` methods.
The lambda has no entity: its body belongs to the enclosing method.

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

Conventions: see [README](README.md). References between rows are `id (name)`. The model follows the decisions on #18, stated on the entity and trait pages (anchors: [IndexedFileAnchor](../entities/IndexedFileAnchor.md); stubs: [TCanBeStub](../traits/TCanBeStub.md); metrics: [metrics](../metrics.md)).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`ui` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Interface](../entities/Interface.md) | name=`Runnable`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub=true |
| T3 | [PrimitiveType](../entities/PrimitiveType.md) | name=`void`; isStub=true |
| T4 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T5 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Outer`; visibility=`public`; parentPackage=P1 (ui); typeContainer=P1 (ui); numberOfLinesOfCode=20 |
| T6 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`Nested`; visibility=`package`; isClassSide=true; typeContainer=T5 (Outer); numberOfLinesOfCode=1 |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Inner`; visibility=`package`; typeContainer=T5 (Outer); numberOfLinesOfCode=5 |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`total`; visibility=`private`; parentType=T5 (Outer) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`bump`; signature=`bump()`; visibility=`package`; parentType=T7 (Outer.Inner); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; visibility=`package`; parentType=T5 (Outer); numberOfLinesOfCode=8; cyclomaticComplexity=1; numberOfStatements=4 (the local class declaration, two local variable declarations, `r.run();`) |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S7; name=`Local`; visibility=`package`; typeContainer=M2 (Outer.run()); numberOfLinesOfCode=1 |
| T9 | [Class](../entities/Class.md) | sourceAnchor=S8; name=`_Anonymous(Runnable)`; typeContainer=M2 (Outer.run()); numberOfLinesOfCode=3 |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S9; name=`run`; signature=`run()`; visibility=`public`; parentType=T9 (_Anonymous(Runnable)); numberOfLinesOfCode=1; cyclomaticComplexity=1; numberOfStatements=0 |
| M4 | [Method](../entities/Method.md) | name=`run`; signature=`run()`; isStub=true; parentType=T1 (Runnable) |
| V2 | [LocalVariable](../entities/LocalVariable.md) | sourceAnchor=S10; name=`r`; parentBehaviouralEntity=M2 (Outer.run()) |
| V3 | [LocalVariable](../entities/LocalVariable.md) | sourceAnchor=S11; name=`a`; parentBehaviouralEntity=M2 (Outer.run()) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S12; typedEntity=V1 (total); declaredType=T2 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S13; typedEntity=M1 (Inner.bump()); declaredType=T3 (void) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S14; typedEntity=M2 (Outer.run()); declaredType=T3 (void) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S15; typedEntity=M3 (Anon.run()); declaredType=T3 (void) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S16; typedEntity=V2 (r); declaredType=T1 (Runnable) |
| E6 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S17; typedEntity=V3 (a); declaredType=T1 (Runnable) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T5 (Outer); superclass=T4 (Object) (implicit: no anchor) |
| H2 | [Inheritance](../entities/Inheritance.md) | subclass=T6 (Nested); superclass=T4 (Object) (implicit: no anchor) |
| H3 | [Inheritance](../entities/Inheritance.md) | subclass=T7 (Inner); superclass=T4 (Object) (implicit: no anchor) |
| H4 | [Inheritance](../entities/Inheritance.md) | subclass=T8 (Local); superclass=T4 (Object) (implicit: no anchor) |
| H5 | [Inheritance](../entities/Inheritance.md) | subclass=T9 (_Anonymous(Runnable)); superclass=T4 (Object) (implicit: no anchor) |
| L1 | [Implementation](../entities/Implementation.md) | sourceAnchor=S18; implementingClass=T9 (_Anonymous(Runnable)); interface=T1 (Runnable) |
| X1 | [Access](../entities/Access.md) | sourceAnchor=S19; accessor=M1 (Inner.bump()); candidates=[V1 (total)]; isWrite=true |
| X2 | [Access](../entities/Access.md) | sourceAnchor=S20; accessor=M1 (Inner.bump()); candidates=[V1 (total)] |
| X3 | [Access](../entities/Access.md) | sourceAnchor=S21; accessor=M2 (Outer.run()) (the lambda body belongs to the enclosing method); candidates=[V1 (total)]; isWrite=true |
| X4 | [Access](../entities/Access.md) | sourceAnchor=S22; accessor=M2 (Outer.run()); candidates=[V2 (r)]; isWrite=true (initialized local variable) |
| X5 | [Access](../entities/Access.md) | sourceAnchor=S23; accessor=M2 (Outer.run()); candidates=[V3 (a)]; isWrite=true (initialized local variable) |
| X6 | [Access](../entities/Access.md) | sourceAnchor=S24; accessor=M2 (Outer.run()); candidates=[V2 (r)] |
| I1 | [Invocation](../entities/Invocation.md) | sourceAnchor=S25; sender=M2 (Outer.run()); receiver=V2 (r); signature=`run()`; candidates=[M4 (Runnable.run())] |
| R1 | [Reference](../entities/Reference.md) | sourceAnchor=S26; referencer=M2 (Outer.run()); referredEntity=T9 (_Anonymous(Runnable)) |

`new Runnable() { ... }` gives a Reference to the anonymous class (R1) and no Invocation: `Runnable` is an interface.

### Source anchors

Every anchor has `encoding` `UTF-8`.

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T5 (Outer) | `ui/Outer.java` | 14 | 361 |
| S2 | T6 (Outer.Nested) | `ui/Outer.java` | 63 | 85 |
| S3 | T7 (Outer.Inner) | `ui/Outer.java` | 92 | 173 |
| S4 | V1 (total) | `ui/Outer.java` | 39 | 56 |
| S5 | M1 (Inner.bump()) | `ui/Outer.java` | 114 | 167 |
| S6 | M2 (Outer.run()) | `ui/Outer.java` | 180 | 359 |
| S7 | T8 (Local) | `ui/Outer.java` | 201 | 215 |
| S8 | T9 (_Anonymous(Runnable)) | `ui/Outer.java` | 276 | 335 |
| S9 | M3 (Anon.run()) | `ui/Outer.java` | 305 | 325 |
| S10 | V2 (r) | `ui/Outer.java` | 225 | 252 |
| S11 | V3 (a) | `ui/Outer.java` | 263 | 335 |
| S12 | E1 | `ui/Outer.java` | 47 | 49 |
| S13 | E2 | `ui/Outer.java` | 114 | 117 |
| S14 | E3 | `ui/Outer.java` | 180 | 183 |
| S15 | E4 | `ui/Outer.java` | 312 | 315 |
| S16 | E5 | `ui/Outer.java` | 225 | 232 |
| S17 | E6 | `ui/Outer.java` | 263 | 270 |
| S18 | L1 | `ui/Outer.java` | 280 | 287 |
| S19 | X1 | `ui/Outer.java` | 140 | 144 |
| S20 | X2 | `ui/Outer.java` | 148 | 152 |
| S21 | X3 | `ui/Outer.java` | 244 | 248 |
| S22 | X4 | `ui/Outer.java` | 234 | 234 |
| S23 | X5 | `ui/Outer.java` | 272 | 272 |
| S24 | X6 | `ui/Outer.java` | 346 | 346 |
| S25 | I1 | `ui/Outer.java` | 346 | 352 |
| S26 | R1 | `ui/Outer.java` | 280 | 287 |

Totals: 19 entities (without anchors), 20 associations, 26 source anchors.

## Unsettled

None.
