# Example 5: lambdas and inner classes

Exercises: static nested class, inner class accessing a field of the outer class, local class, anonymous
class, lambda expression (the metamodel has no lambda entity), local variables, `void` methods.
Many rows are gaps: the docs say what the metamodel lacks, not what to build.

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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (GAP-1); `encoding` is not written (GAP-4); associations carry no anchor (GAP-2); packages carry no anchor (GAP-3); one entity per type (GAP-5); no SourceLanguage entity (GAP-6); stub properties limited to what the use shows (GAP-7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`ui` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Interface](../entities/Interface.md) | name=`Runnable`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: GAP-9 |
| T3 | (entity class not named by the docs) | name=`void`; entity type and isStub: GAP-10 |
| T4 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Outer`; visibility=`public`; parentPackage=P1 (ui); typeContainer=P1 (ui); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T5 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`Nested`; isClassSide=true; typeContainer=T4 (Outer); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T6 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Inner`; typeContainer=T4 (Outer); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`total`; visibility=`private`; parentType=T4 (Outer) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`bump`; signature=`bump()`; parentType=T6 (Outer.Inner); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; parentType=T4 (Outer); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S7; name=`Local`; typeContainer=M2 (Outer.run()) (the method containing the declaration); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S8; name: GAP-15; typeContainer=M2 (Outer.run()); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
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
| X3 | [Access](../entities/Access.md) | accessor=M2 (Outer.run()); candidates=[V1 (total)]; isWrite=true; accessor of the write in the lambda body: GAP-16 |
| I1 | [Invocation](../entities/Invocation.md) | sender=M2 (Outer.run()); receiver=V2 (r); signature=`run()`; candidates=[M4 (Runnable.run()), M3 (Anon.run())]; candidates: GAP-17 |
| I2 | [Invocation](../entities/Invocation.md) | sender=M2 (Outer.run()); receiver: GAP-12; signature=`Runnable()`; candidates: GAP-18 |
| L1 | [Implementation](../entities/Implementation.md) | implementingClass=T8 (anonymous Runnable); interface=T1 (Runnable); written: GAP-19 |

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

Totals: 18 entities (without anchors), 12 associations, 11 source anchors.

## Unsettled

- [metrics](../metrics.md): stored metric `numberOfLinesOfCode` (what it counts is an open question); it is left out of every entity row, and shown as a marker only on Class and Method rows
- [metrics](../metrics.md): stored metrics `numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`, `cyclomaticComplexity` (what they count is an open question); they are left out of every Method row

## Gaps found

1. **GAP-1**: Which byte range a `sourceAnchor` covers for each entity (modifiers, annotations, comments, body, closing `;` included or not). Provisional convention used here: from the first modifier or annotation (else the first token of the declaration) to the last byte of the declaration (closing `}` or `;`); a parameter from its type to its name; a type parameter from its name to the end of its bound; a local variable from its type to the end of its initializer, without the `;`. Missing from: [IndexedFileAnchor](../entities/IndexedFileAnchor.md), [TSourceEntity](../traits/TSourceEntity.md).
2. **GAP-2**: Whether associations (Access, Invocation, EntityTyping, Inheritance, Implementation, Reference, Import, ...) have a `sourceAnchor` and which range it covers; none is written here. Missing from: [TAssociation](../traits/TAssociation.md), [TSourceEntity](../traits/TSourceEntity.md).
3. **GAP-3**: Whether a Package has a `sourceAnchor` (it spans several files); none is written here. Missing from: [Package](../entities/Package.md).
4. **GAP-4**: The value of `encoding` of an anchor (and whether it is set); not written here. Missing from: [TFileAnchor](../traits/TFileAnchor.md).
5. **GAP-5**: Whether one entity per type is shared by all uses in the model (one `String` for every typing); written that way here. Missing from: [README](../README.md) / [Type](../entities/Type.md).
6. **GAP-6**: Whether entities are linked to a SourceLanguage entity (and to which instance); none is written here. Missing from: [SourceLanguage](../entities/SourceLanguage.md), [TSourceEntity](../traits/TSourceEntity.md).
7. **GAP-7**: Which properties a stub carries beyond `name`, `isStub` and its container: the source reveals nothing else about a library entity (visibility, modifiers, typing of its members, its superclass); only what the use shows is written. Also which package a stub belongs to (taken from the fully qualified name or the import) and whether stub methods get a `signature`. Missing from: [TCanBeStub](../traits/TCanBeStub.md).
8. **GAP-8**: Whether a top-level class sets both `parentPackage` and `typeContainer` (the package) or only one; both are written here. Missing from: [Class](../entities/Class.md), [Type](../entities/Type.md).
9. **GAP-9**: Whether a PrimitiveType such as `int` is a stub (`isStub`) and what its `typeContainer` is; neither is written here. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [TCanBeStub](../traits/TCanBeStub.md).
10. **GAP-10**: Which entity (and which container) stands for `void` as a method result: a type named `void`, but its entity class is not named; written as `void` of unknown entity type. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [Method](../entities/Method.md).
11. **GAP-11**: Whether a class with no declared constructor gets an (implicit) default constructor Method, and whether an implicit `super()` call is an Invocation; none is written here. Missing from: [Method](../entities/Method.md), [Invocation](../entities/Invocation.md).
12. **GAP-12**: The `receiver` of an invocation `new B()` of a constructor (the class B? unset?). Missing from: [Invocation](../entities/Invocation.md).
13. **GAP-13**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
14. **GAP-14**: Where a local class lives: the docs only say an extractor can set the container of a class to a method for anonymous classes and that there is no property for local classes; `typeContainer` = the method is written here. Missing from: [Class](../entities/Class.md).
15. **GAP-15**: The `name` of an anonymous class (Famix recognises one by a digits-only name or a name matching `*_anonymous_*`, but never says which name is given). Missing from: [Type](../entities/Type.md).
16. **GAP-16**: Which behavioural entity is the accessor / sender of an access or invocation inside a lambda body (there is no lambda entity; the enclosing method `run()` is written here), and what represents the lambda itself and its parameters. Missing from: [Method](../entities/Method.md), [Parameter](../entities/Parameter.md).
17. **GAP-17**: Whether the candidates of `r.run()` list overriding methods found in the analysed code (`Anon.run()`) beside the stub `Runnable.run()` (`r` is a lambda here, so the anonymous class is not even the runtime target). Missing from: [Invocation](../entities/Invocation.md).
18. **GAP-18**: What `new Runnable() { ... }` invokes: the constructor of the anonymous class (it has none declared), or a stub constructor of the interface `Runnable`; no candidate written. Missing from: [Class](../entities/Class.md), [Invocation](../entities/Invocation.md).
19. **GAP-19**: Whether an anonymous class `new I() { }` has an Implementation to `I` (or an Inheritance to `C` for `new C() { }`); it is written here as an Implementation. Missing from: [Class](../entities/Class.md), [Implementation](../entities/Implementation.md).
