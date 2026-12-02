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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (GAP-1); `encoding` is not written (GAP-4); associations carry no anchor (GAP-2); packages carry no anchor (GAP-3); one entity per type (GAP-5); no SourceLanguage entity (GAP-6); stub properties limited to what the use shows (GAP-7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`shop` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: GAP-13 |
| T3 | [Class](../entities/Class.md) | sourceAnchor=S1; name=`Counter`; visibility=`public`; parentPackage=P1 (shop); typeContainer=P1 (shop); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S2; name=`count`; visibility=`private`; parentType=T3 (Counter) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S3; name=`label`; visibility=`private`; isFinal=true; parentType=T3 (Counter) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S4; name=`Counter`; signature=`Counter(String)`; visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`next`; signature=`next()`; visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`describe`; signature=`describe()`; visibility=`public`; parentType=T3 (Counter); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Initializer](../entities/Initializer.md) | name=`<Initializer>`; parentType=T3 (Counter); signature, visibility, typing: GAP-14 |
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

1. **GAP-1**: Which byte range a `sourceAnchor` covers for each entity (modifiers, annotations, comments, body, closing `;` included or not). Provisional convention used here: from the first modifier or annotation (else the first token of the declaration) to the last byte of the declaration (closing `}` or `;`); a parameter from its type to its name; a type parameter from its name to the end of its bound; a local variable from its type to the end of its initializer, without the `;`. Missing from: [IndexedFileAnchor](../entities/IndexedFileAnchor.md), [TSourceEntity](../traits/TSourceEntity.md).
2. **GAP-2**: Whether associations (Access, Invocation, EntityTyping, Inheritance, Implementation, Reference, Import, ...) have a `sourceAnchor` and which range it covers; none is written here. Missing from: [TAssociation](../traits/TAssociation.md), [TSourceEntity](../traits/TSourceEntity.md).
3. **GAP-3**: Whether a Package has a `sourceAnchor` (it spans several files); none is written here. Missing from: [Package](../entities/Package.md).
4. **GAP-4**: The value of `encoding` of an anchor (and whether it is set); not written here. Missing from: [TFileAnchor](../traits/TFileAnchor.md).
5. **GAP-5**: Whether one entity per type is shared by all uses in the model (one `String` for every typing); written that way here. Missing from: [README](../README.md) / [Type](../entities/Type.md).
6. **GAP-6**: Whether entities are linked to a SourceLanguage entity (and to which instance); none is written here. Missing from: [SourceLanguage](../entities/SourceLanguage.md), [TSourceEntity](../traits/TSourceEntity.md).
7. **GAP-7**: Which properties a stub carries beyond `name`, `isStub` and its container: the source reveals nothing else about a library entity (visibility, modifiers, typing of its members, its superclass); only what the use shows is written. Also which package a stub belongs to (taken from the fully qualified name or the import) and whether stub methods get a `signature`. Missing from: [TCanBeStub](../traits/TCanBeStub.md).
8. **GAP-8**: Whether a top-level class sets both `parentPackage` and `typeContainer` (the package) or only one; both are written here. Missing from: [Class](../entities/Class.md), [Type](../entities/Type.md).
9. **GAP-9**: When an ImplicitVariable `this` / `super` entity exists (only when written in the source? for every method?) and whether using `this.f` also creates an Access to the ImplicitVariable; here one ImplicitVariable per method for each of `this`/`super` written, and no Access to it. Missing from: [ImplicitVariable](../entities/ImplicitVariable.md), [Access](../entities/Access.md).
10. **GAP-10**: Whether a constructor has no `typing` or a typing to a type named `void`; the docs accept both. No typing written here. Missing from: [Method](../entities/Method.md).
11. **GAP-11**: Which range an implicit variable or an Initializer anchor covers (they have no text in the source); none written. Missing from: [ImplicitVariable](../entities/ImplicitVariable.md), [Initializer](../entities/Initializer.md).
12. **GAP-12**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
13. **GAP-13**: Whether a PrimitiveType such as `int` is a stub (`isStub`) and what its `typeContainer` is; neither is written here. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [TCanBeStub](../traits/TCanBeStub.md).
14. **GAP-14**: The `signature`, `visibility` and `typing` of an Initializer, whether one Initializer covers all field initializers of a class (static ones separately?), and whether `int count = 0` makes it write `count` (an Access). Missing from: [Initializer](../entities/Initializer.md).
