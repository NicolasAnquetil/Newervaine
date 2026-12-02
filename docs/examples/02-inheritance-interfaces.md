# Example 2: inheritance and interfaces

Exercises: interface, interface extending an interface, abstract class, `implements` with a library
interface, `extends`, abstract and overriding methods, `super`, a static call on a library class
(Invocation and Reference), stubs in nested packages, the implicit superclass `Object`.

## Program

File `zoo/Named.java`:

```java
package zoo;

public interface Named {
    String name();
}

interface Pet extends Named { }
```

File `zoo/Animal.java`:

```java
package zoo;

public abstract class Animal implements Named, java.io.Serializable {
    public abstract String sound();
}

class Dog extends Animal {
    public String name() {
        return super.toString();
    }

    public String sound() {
        return System.lineSeparator();
    }
}
```

## Expected FamixJava model

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (GAP-1); `encoding` is not written (GAP-4); associations carry no anchor (GAP-2); packages carry no anchor (GAP-3); one entity per type (GAP-5); no SourceLanguage entity (GAP-6); stub properties limited to what the use shows (GAP-7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`zoo` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`io`; isStub=true; parentPackage=P2 (java) |
| T1 | [Interface](../entities/Interface.md) | name=`Serializable`; isStub=true; parentPackage=P3 (io); typeContainer=P3 (io) |
| P4 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T2 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang) |
| T3 | [Class](../entities/Class.md) | name=`System`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang) |
| T4 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang) |
| T5 | [Interface](../entities/Interface.md) | sourceAnchor=S1; name=`Named`; visibility=`public`; parentPackage=P1 (zoo); typeContainer=P1 (zoo) |
| T6 | [Interface](../entities/Interface.md) | sourceAnchor=S2; name=`Pet`; parentPackage=P1 (zoo); typeContainer=P1 (zoo) |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Animal`; visibility=`public`; isAbstract=true; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Dog`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`name`; signature=`name()`; parentType=T5 (Named); isAbstract: GAP-12; visibility: GAP-14; stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`sound`; signature=`sound()`; visibility=`public`; isAbstract=true; parentType=T7 (Animal); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`name`; signature=`name()`; visibility=`public`; parentType=T8 (Dog); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`sound`; signature=`sound()`; visibility=`public`; parentType=T8 (Dog); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M5 | [Method](../entities/Method.md) | name=`toString`; signature=`toString()`; isStub=true; parentType=T4 (Object) |
| M6 | [Method](../entities/Method.md) | name=`lineSeparator`; signature=`lineSeparator()`; isStub=true; parentType=T3 (System); isClassSide: GAP-15 |
| V1 | [ImplicitVariable](../entities/ImplicitVariable.md) | name=`super`; parentBehaviouralEntity=M3 (Dog.name()) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M1 (Named.name()); declaredType=T2 (String) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (Animal.sound()); declaredType=T2 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M3 (Dog.name()); declaredType=T2 (String) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M4 (Dog.sound()); declaredType=T2 (String) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T6 (Pet); superclass=T5 (Named) |
| H2 | [Inheritance](../entities/Inheritance.md) | subclass=T8 (Dog); superclass=T7 (Animal) |
| L1 | [Implementation](../entities/Implementation.md) | implementingClass=T7 (Animal); interface=T5 (Named) |
| L2 | [Implementation](../entities/Implementation.md) | implementingClass=T7 (Animal); interface=T1 (Serializable) |
| I1 | [Invocation](../entities/Invocation.md) | sender=M3 (Dog.name()); receiver=V1 (super); signature=`toString()`; candidates=[M5 (Object.toString())] |
| I2 | [Invocation](../entities/Invocation.md) | sender=M4 (Dog.sound()); receiver=T3 (System); signature=`lineSeparator()`; candidates=[M6 (System.lineSeparator())] |
| R1 | [Reference](../entities/Reference.md) | referencer=M4 (Dog.sound()); referredEntity=T3 (System) |

### Source anchors

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T5 (Named) | `zoo/Named.java` | 15 | 59 |
| S2 | T6 (Pet) | `zoo/Named.java` | 62 | 92 |
| S3 | T7 (Animal) | `zoo/Animal.java` | 15 | 121 |
| S4 | T8 (Dog) | `zoo/Animal.java` | 124 | 291 |
| S5 | M1 (Named.name()) | `zoo/Named.java` | 44 | 57 |
| S6 | M2 (Animal.sound()) | `zoo/Animal.java` | 89 | 119 |
| S7 | M3 (Dog.name()) | `zoo/Animal.java` | 155 | 215 |
| S8 | M4 (Dog.sound()) | `zoo/Animal.java` | 222 | 289 |

Totals: 19 entities (without anchors), 11 associations, 8 source anchors.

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
10. **GAP-10**: Whether a class with no declared constructor gets an (implicit) default constructor Method, and whether an implicit `super()` call is an Invocation; none is written here. Missing from: [Method](../entities/Method.md), [Invocation](../entities/Invocation.md).
11. **GAP-11**: Whether a class without `extends` clause gets an Inheritance to `java.lang.Object` (and whether such a stub is then created); none is written here. Missing from: [Inheritance](../entities/Inheritance.md).
12. **GAP-12**: Whether an interface method without body is `isAbstract`. Missing from: [Interface](../entities/Interface.md), [Method](../entities/Method.md).
13. **GAP-13**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
14. **GAP-14**: The `visibility` of an interface method without modifier (implicitly public, JLS 9.4): `'public'` as in the language, or unset as written in the source? Missing from: [Interface](../entities/Interface.md), [THasVisibility](../traits/THasVisibility.md).
15. **GAP-15**: Whether a stub method used through `Type.m()` is `isClassSide` (static): the call suggests it, the source does not state it. Missing from: [TCanBeStub](../traits/TCanBeStub.md), [TCanBeClassSide](../traits/TCanBeClassSide.md).
16. **GAP-16**: Whether the candidates of `super.toString()` also list overriding methods of subclasses of `Object` in the model (here: only the stub `Object.toString()`), and whether `Dog.name()` itself is a candidate. Missing from: [Invocation](../entities/Invocation.md).
17. **GAP-17**: Whether a stub `Object` must exist when only `super.toString()` uses it, and what `Animal`'s superclass is (the call implies `Object`). Missing from: [Inheritance](../entities/Inheritance.md), [TCanBeStub](../traits/TCanBeStub.md).
