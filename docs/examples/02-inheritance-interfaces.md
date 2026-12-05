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

Conventions: see [README](README.md). References between rows are `id (name)`. The model follows the decisions on #18, stated on the entity and trait pages (anchors: [IndexedFileAnchor](../entities/IndexedFileAnchor.md); stubs: [TCanBeStub](../traits/TCanBeStub.md); metrics: [metrics](../metrics.md)).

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
| T5 | [Interface](../entities/Interface.md) | sourceAnchor=S1; name=`Named`; visibility=`public`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode=3 |
| T6 | [Interface](../entities/Interface.md) | sourceAnchor=S2; name=`Pet`; visibility=`package`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode=1 |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S3; name=`Animal`; visibility=`public`; isAbstract=true; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode=3 |
| T8 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Dog`; visibility=`package`; parentPackage=P1 (zoo); typeContainer=P1 (zoo); numberOfLinesOfCode=9 |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S5; name=`name`; signature=`name()`; visibility=`public`; isAbstract=true; parentType=T5 (Named); numberOfLinesOfCode=1; cyclomaticComplexity=1; numberOfStatements=0 |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`sound`; signature=`sound()`; visibility=`public`; isAbstract=true; parentType=T7 (Animal); numberOfLinesOfCode=1; cyclomaticComplexity=1; numberOfStatements=0 |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`name`; signature=`name()`; visibility=`public`; parentType=T8 (Dog); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M4 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`sound`; signature=`sound()`; visibility=`public`; parentType=T8 (Dog); numberOfLinesOfCode=3; cyclomaticComplexity=1; numberOfStatements=1 |
| M5 | [Method](../entities/Method.md) | name=`toString`; signature=`toString()`; isStub=true; parentType=T4 (Object) |
| M6 | [Method](../entities/Method.md) | name=`lineSeparator`; signature=`lineSeparator()`; isStub=true; isClassSide=true; parentType=T3 (System) |
| V1 | [ImplicitVariable](../entities/ImplicitVariable.md) | sourceAnchor=S9; name=`super`; parentBehaviouralEntity=M3 (Dog.name()) |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S10; typedEntity=M1 (Named.name()); declaredType=T2 (String) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S11; typedEntity=M2 (Animal.sound()); declaredType=T2 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S12; typedEntity=M3 (Dog.name()); declaredType=T2 (String) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S13; typedEntity=M4 (Dog.sound()); declaredType=T2 (String) |
| H1 | [Inheritance](../entities/Inheritance.md) | sourceAnchor=S14; subclass=T6 (Pet); superclass=T5 (Named) |
| H2 | [Inheritance](../entities/Inheritance.md) | sourceAnchor=S15; subclass=T8 (Dog); superclass=T7 (Animal) |
| H3 | [Inheritance](../entities/Inheritance.md) | subclass=T7 (Animal); superclass=T4 (Object) (implicit: no anchor) |
| L1 | [Implementation](../entities/Implementation.md) | sourceAnchor=S16; implementingClass=T7 (Animal); interface=T5 (Named) |
| L2 | [Implementation](../entities/Implementation.md) | sourceAnchor=S17; implementingClass=T7 (Animal); interface=T1 (Serializable) |
| X1 | [Access](../entities/Access.md) | sourceAnchor=S18; accessor=M3 (Dog.name()); candidates=[V1 (super)] |
| I1 | [Invocation](../entities/Invocation.md) | sourceAnchor=S19; sender=M3 (Dog.name()); receiver=V1 (super); signature=`toString()`; candidates=[M5 (Object.toString())] |
| I2 | [Invocation](../entities/Invocation.md) | sourceAnchor=S20; sender=M4 (Dog.sound()); receiver=T3 (System); signature=`lineSeparator()`; candidates=[M6 (System.lineSeparator())] |
| R1 | [Reference](../entities/Reference.md) | sourceAnchor=S21; referencer=M4 (Dog.sound()); referredEntity=T3 (System) |

### Source anchors

Every anchor has `encoding` `UTF-8`.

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
| S9 | V1 (super), first occurrence | `zoo/Animal.java` | 193 | 197 |
| S10 | E1 | `zoo/Named.java` | 44 | 49 |
| S11 | E2 | `zoo/Animal.java` | 105 | 110 |
| S12 | E3 | `zoo/Animal.java` | 162 | 167 |
| S13 | E4 | `zoo/Animal.java` | 229 | 234 |
| S14 | H1 | `zoo/Named.java` | 84 | 88 |
| S15 | H2 | `zoo/Animal.java` | 142 | 147 |
| S16 | L1 | `zoo/Animal.java` | 55 | 59 |
| S17 | L2 | `zoo/Animal.java` | 62 | 81 |
| S18 | X1 | `zoo/Animal.java` | 193 | 197 |
| S19 | I1 | `zoo/Animal.java` | 193 | 208 |
| S20 | I2 | `zoo/Animal.java` | 261 | 282 |
| S21 | R1 | `zoo/Animal.java` | 261 | 266 |

Totals: 19 entities (without anchors), 13 associations, 21 source anchors.

## Unsettled

None.
