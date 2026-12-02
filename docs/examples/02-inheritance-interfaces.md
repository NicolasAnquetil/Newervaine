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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (G1); `encoding` is not written (G4); associations carry no anchor (G2); packages carry no anchor (G3); one entity per type (G5); no SourceLanguage entity (G6); stub properties limited to what the use shows (G7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`zoo` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`io`; isStub=true; parentPackage=P2 (java) |
| T1 | [Interface](../entities/Interface.md) | name=`Serializable`; isStub=true; parentPackage=P3 (io); typeContainer=P3 (io) |
| P4 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T2 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang); entity kind: G12 |
| T3 | [Class](../entities/Class.md) | name=`System`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang); entity kind: G12 |
| T4 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P4 (lang); typeContainer=P4 (lang); entity kind: G12 |
| T5 | [Interface](../entities/Interface.md) | sourceAnchor=S1; name=`Named`; visibility=`public`; parentPackage=P1 (zoo); typeContainer=P1 (zoo) |
| T6 | [Interface](../entities/Interface.md) | sourceAnchor=S2; name=`Pet`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); visibility=`package` |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Animal`; visibility=`public`; isAbstract=true; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Dog`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); visibility=`package`; numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`name`; signature=`name()`; parentType=T5 (Named); isAbstract: G19; visibility: G20; stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`sound`; signature=`sound()`; visibility=`public`; isAbstract=true; parentType=T7 (Animal); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`name`; signature=`name()`; visibility=`public`; parentType=T8 (Dog); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M4 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`sound`; signature=`sound()`; visibility=`public`; parentType=T8 (Dog); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M5 | [Method](../entities/Method.md) | name=`toString`; signature=`toString()`; isStub=true; parentType=T4 (Object) |
| M6 | [Method](../entities/Method.md) | name=`lineSeparator`; signature=`lineSeparator()`; isStub=true; parentType=T3 (System); isClassSide: G21 |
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

Gaps hit by this example (descriptions and missing pages: [README](README.md#gaps-found-by-the-examples)): G1, G2, G3, G4, G5, G6, G7, G8, G9, G12, G13, G17, G18, G19, G20, G21, G22, G23.
