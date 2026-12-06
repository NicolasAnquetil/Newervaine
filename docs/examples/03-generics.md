# Example 3: generics

Exercises: generic class with a bounded type parameter, generic method, a field typed by a type
parameter, an import, uses of a parameterized type (`List<T>`, `Box<Integer>`), stubs.
`IntBox extends Box<Integer>` follows the model of [Concretization](../entities/Concretization.md); the use `List<T>`
(a type parameter as type argument) is UNSETTLED: see the open question of that page.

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

Conventions: see [README](README.md). References between rows are `id (name)`. The model follows the decisions on #18, stated on the entity and trait pages (anchors: [IndexedFileAnchor](../entities/IndexedFileAnchor.md); stubs: [TCanBeStub](../traits/TCanBeStub.md); parametric uses: [Concretization](../entities/Concretization.md); metrics: [metrics](../metrics.md)).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`util` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`Number`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [Class](../entities/Class.md) | name=`Integer`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T3 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| P4 | [Package](../entities/Package.md) | name=`util`; isStub=true; parentPackage=P2 (java) |
| T4 | [ParametricInterface](../entities/ParametricInterface.md) | name=`List`; isStub=true; parentPackage=P4 (util); typeContainer=P4 (util) (generic: `E` from the classpath) |
| T5 | [TypeParameter](../entities/TypeParameter.md) | name=`E`; isStub=true; genericEntity=T4 (List); typeContainer=T4 (List); upperBound=T3 (Object) |
| T6 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub=true |
| T7 | [ParametricClass](../entities/ParametricClass.md) | sourceAnchor=S1; name=`Box`; visibility=`public`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode=16 |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S2; name=`IntBox`; visibility=`package`; parentPackage=P1 (util); typeContainer=P1 (util); numberOfLinesOfCode=1 |
| T9 | [TypeParameter](../entities/TypeParameter.md) | sourceAnchor=S3; name=`T`; genericEntity=T7 (Box); typeContainer=T7 (Box); upperBound=T1 (Number) |
| V1 | [Attribute](../entities/Attribute.md) | sourceAnchor=S4; name=`value`; visibility=`private`; parentType=T7 (Box) |
| V2 | [Attribute](../entities/Attribute.md) | sourceAnchor=S5; name=`items`; visibility=`private`; parentType=T7 (Box) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`get`; signature=`get()`; visibility=`public`; parentType=T7 (Box); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M2 | [ParametricMethod](../entities/ParametricMethod.md) | sourceAnchor=S7; name=`pick`; signature=`pick(R)`; visibility=`public`; parentType=T7 (Box); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| T10 | [TypeParameter](../entities/TypeParameter.md) | sourceAnchor=S8; name=`R`; genericEntity=M2 (pick(R)); typeContainer=M2 (pick(R)); upperBound=T3 (Object) |
| V3 | [Parameter](../entities/Parameter.md) | sourceAnchor=S9; name=`other`; parentBehaviouralEntity=M2 (pick(R)) |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S10; name=`count`; signature=`count()`; visibility=`public`; parentType=T7 (Box); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M4 | [Method](../entities/Method.md) | name=`size`; signature=`size()`; isStub=true; parentType=T4 (List) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S12; typedEntity=V1 (value); declaredType=T9 (T) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S13; typedEntity=V2 (items); declaredType=T4 (List); UNSETTLED: whether it is a ParametricEntityTyping and which concretization of `E` it carries (`T`, a type parameter, is the type argument): see [Concretization](../entities/Concretization.md) open question |
| E3 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S14; typedEntity=M1 (get()); declaredType=T9 (T) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S15; typedEntity=M2 (pick(R)); declaredType=T10 (R) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S16; typedEntity=V3 (other); declaredType=T10 (R) |
| E6 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S17; typedEntity=M3 (count()); declaredType=T6 (int) |
| H1 | [ParametricInheritance](../entities/ParametricInheritance.md) | sourceAnchor=S18; subclass=T8 (IntBox); superclass=T7 (Box); concretizations=[C1] |
| H2 | [Inheritance](../entities/Inheritance.md) | subclass=T7 (Box); superclass=T3 (Object) (implicit: no anchor) |
| C1 | [Concretization](../entities/Concretization.md) | sourceAnchor=S24; triggeringAssociation=H1; typeArgument=T2 (Integer); typeParameter=T9 (T) |
| G1 | [Import](../entities/Import.md) | sourceAnchor=S11; importingEntity=T7 (Box); importedEntity=T4 (List) |
| G2 | [Import](../entities/Import.md) | sourceAnchor=S23; importingEntity=T8 (IntBox); importedEntity=T4 (List) |
| X1 | [Access](../entities/Access.md) | sourceAnchor=S19; accessor=M1 (get()); candidates=[V1 (value)] |
| X2 | [Access](../entities/Access.md) | sourceAnchor=S20; accessor=M2 (pick(R)); candidates=[V3 (other)] |
| X3 | [Access](../entities/Access.md) | sourceAnchor=S21; accessor=M3 (count()); candidates=[V2 (items)] |
| I1 | [Invocation](../entities/Invocation.md) | sourceAnchor=S22; sender=M3 (count()); receiver=V2 (items); signature=`size()`; candidates=[M4 (size())] |

### Source anchors

Every anchor has `encoding` `UTF-8`. A Concretization has no row here: no page states a range for it.

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T7 (Box) | `util/Box.java` | 40 | 298 |
| S2 | T8 (IntBox) | `util/Box.java` | 301 | 337 |
| S3 | T9 (T) | `util/Box.java` | 57 | 72 |
| S4 | V1 (value) | `util/Box.java` | 81 | 96 |
| S5 | V2 (items) | `util/Box.java` | 102 | 123 |
| S6 | M1 (get()) | `util/Box.java` | 130 | 173 |
| S7 | M2 (pick(R)) | `util/Box.java` | 180 | 235 |
| S8 | T10 (R) | `util/Box.java` | 188 | 188 |
| S9 | V3 (other) | `util/Box.java` | 198 | 204 |
| S10 | M3 (count()) | `util/Box.java` | 242 | 296 |
| S11 | G1 | `util/Box.java` | 16 | 37 |
| S12 | E1 | `util/Box.java` | 89 | 89 |
| S13 | E2 | `util/Box.java` | 110 | 116 |
| S14 | E3 | `util/Box.java` | 137 | 137 |
| S15 | E4 | `util/Box.java` | 191 | 191 |
| S16 | E5 | `util/Box.java` | 198 | 198 |
| S17 | E6 | `util/Box.java` | 249 | 251 |
| S18 | H1 | `util/Box.java` | 322 | 333 |
| S19 | X1 | `util/Box.java` | 162 | 166 |
| S20 | X2 | `util/Box.java` | 224 | 228 |
| S21 | X3 | `util/Box.java` | 278 | 282 |
| S22 | I1 | `util/Box.java` | 278 | 289 |
| S23 | G2 | `util/Box.java` | 16 | 37 |
| S24 | C1 | `util/Box.java` | 326 | 332 |

Totals: 21 entities (without anchors), 15 associations, 24 source anchors.

## Unsettled

- [Concretization](../entities/Concretization.md): the use `List<T> items`, where the type argument is itself a type parameter: which association (plain or Parametric*) and which Concretization it carries. Only row E2 leaves this out.
