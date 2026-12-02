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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (GAP-1); `encoding` is not written (GAP-4); associations carry no anchor (GAP-2); packages carry no anchor (GAP-3); one entity per type (GAP-5); no SourceLanguage entity (GAP-6); stub properties limited to what the use shows (GAP-7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`util` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`Number`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [Class](../entities/Class.md) | name=`Integer`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); whether it exists at all (used only as the type argument of `Box<Integer>`): UNSETTLED: see [Concretization](../entities/Concretization.md) open question |
| P4 | [Package](../entities/Package.md) | name=`util`; isStub=true; parentPackage=P2 (java) |
| T3 | [Interface](../entities/Interface.md) | name=`List`; isStub=true; parentPackage=P4 (util); typeContainer=P4 (util); type of the stub: GAP-13 |
| T4 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: GAP-9 |
| T5 | [ParametricClass](../entities/ParametricClass.md) | sourceAnchor=S1; name=`Box`; visibility=`public`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T6 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`IntBox`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T7 | [TypeParameter](../entities/TypeParameter.md) | sourceAnchor=S3; name=`T`; genericEntity=T5 (Box); upperBound=T1 (Number); typeContainer: GAP-14 |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`value`; visibility=`private`; parentType=T5 (Box) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S5; name=`items`; visibility=`private`; parentType=T5 (Box) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`get`; signature=`get()`; visibility=`public`; parentType=T5 (Box); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [ParametricMethod](../entities/ParametricMethod.md) | sourceAnchor=S7; name=`pick`; signature=`pick(R)`; visibility=`public`; parentType=T5 (Box); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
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

1. **GAP-1**: Which byte range a `sourceAnchor` covers for each entity (modifiers, annotations, comments, body, closing `;` included or not). Provisional convention used here: from the first modifier or annotation (else the first token of the declaration) to the last byte of the declaration (closing `}` or `;`); a parameter from its type to its name; a type parameter from its name to the end of its bound; a local variable from its type to the end of its initializer, without the `;`. Missing from: [IndexedFileAnchor](../entities/IndexedFileAnchor.md), [TSourceEntity](../traits/TSourceEntity.md).
2. **GAP-2**: Whether associations (Access, Invocation, EntityTyping, Inheritance, Implementation, Reference, Import, ...) have a `sourceAnchor` and which range it covers; none is written here. Missing from: [TAssociation](../traits/TAssociation.md), [TSourceEntity](../traits/TSourceEntity.md).
3. **GAP-3**: Whether a Package has a `sourceAnchor` (it spans several files); none is written here. Missing from: [Package](../entities/Package.md).
4. **GAP-4**: The value of `encoding` of an anchor (and whether it is set); not written here. Missing from: [TFileAnchor](../traits/TFileAnchor.md).
5. **GAP-5**: Whether one entity per type is shared by all uses in the model (one `String` for every typing); written that way here. Missing from: [README](../README.md) / [Type](../entities/Type.md).
6. **GAP-6**: Whether entities are linked to a SourceLanguage entity (and to which instance); none is written here. Missing from: [SourceLanguage](../entities/SourceLanguage.md), [TSourceEntity](../traits/TSourceEntity.md).
7. **GAP-7**: Which properties a stub carries beyond `name`, `isStub` and its container: the source reveals nothing else about a library entity (visibility, modifiers, typing of its members, its superclass); only what the use shows is written. Also which package a stub belongs to (taken from the fully qualified name or the import) and whether stub methods get a `signature`. Missing from: [TCanBeStub](../traits/TCanBeStub.md).
8. **GAP-8**: Whether a top-level class sets both `parentPackage` and `typeContainer` (the package) or only one; both are written here. Missing from: [Class](../entities/Class.md), [Type](../entities/Type.md).
9. **GAP-9**: Whether a PrimitiveType such as `int` is a stub (`isStub`) and what its `typeContainer` is; neither is written here. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [TCanBeStub](../traits/TCanBeStub.md).
10. **GAP-10**: Whether a class with no declared constructor gets an (implicit) default constructor Method, and whether an implicit `super()` call is an Invocation; none is written here. Missing from: [Method](../entities/Method.md), [Invocation](../entities/Invocation.md).
11. **GAP-11**: Which entity (and which container) stands for `void` as a method result: a type named `void`, but its entity class is not named; written as `void` of unknown entity type. Missing from: [PrimitiveType](../entities/PrimitiveType.md), [Method](../entities/Method.md).
12. **GAP-12**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
13. **GAP-13**: Whether the stub `java.util.List`, known only from `List<T>`, is an Interface or a ParametricInterface (with a stub TypeParameter `E`): the source of the program does not reveal that it is generic. Missing from: [ParametricInterface](../entities/ParametricInterface.md), [TCanBeStub](../traits/TCanBeStub.md).
14. **GAP-14**: The container (`typeContainer`) of a TypeParameter, and whether a TypeParameter is a stub; none written. Missing from: [TypeParameter](../entities/TypeParameter.md).
15. **GAP-15**: Which `signature` a method with a type-parameter-typed parameter gets: `pick(R)` (the name of the type variable) is written here; the erasure `pick(Object)` is not excluded by the docs. Missing from: [THasSignature](../traits/THasSignature.md).
16. **GAP-16**: Whether the implicit bound `Object` of an unbounded type parameter (`R`) is recorded as `upperBound`; none written. Missing from: [TypeParameter](../entities/TypeParameter.md).
17. **GAP-17**: Which type is the `importingEntity` of an Import when the file declares several types (here `Box`, the first one, is written): the metamodel has no compilation unit. Missing from: [Import](../entities/Import.md).
