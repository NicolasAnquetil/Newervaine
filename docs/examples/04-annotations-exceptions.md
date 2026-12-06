# Example 4: annotations and exceptions

Exercises: annotation type with elements (one with a default), annotation use with a value, exception
class, `throws` / `try` / `catch` / `throw`, `synchronized`, a constructor invocation, an invocation without
explicit receiver, a method returning `void`.

## Program

File `app/Retry.java`:

```java
package app;

public @interface Retry {
    int times();
    String reason() default "none";
}
```

File `app/Job.java`:

```java
package app;

public class Job {
    @Retry(times = 3)
    public synchronized void run() throws JobException {
        try {
            work();
        } catch (IllegalStateException e) {
            throw new JobException();
        }
    }

    void work() { }
}

class JobException extends Exception {
    JobException() { }
}
```

## Expected FamixJava model

Conventions: see [README](README.md). References between rows are `id (name)`. The model follows the decisions on #18, stated on the entity and trait pages (anchors: [IndexedFileAnchor](../entities/IndexedFileAnchor.md); stubs: [TCanBeStub](../traits/TCanBeStub.md); metrics: [metrics](../metrics.md)).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`app` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [Exception](../entities/Exception.md) | name=`Exception`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T3 | [Exception](../entities/Exception.md) | name=`IllegalStateException`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T4 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub=true |
| T5 | [PrimitiveType](../entities/PrimitiveType.md) | name=`void`; isStub=true |
| T6 | [AnnotationType](../entities/AnnotationType.md) | sourceAnchor=S1; name=`Retry`; visibility=`public`; parentPackage=P1 (app); annotationTypesContainer=P1 (app) (`typeContainer` answers the same entity) |
| V1 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S2; name=`times`; parentType=T6 (Retry) |
| V2 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S3; name=`reason`; parentType=T6 (Retry) (the default `"none"` is not held) |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Job`; visibility=`public`; parentPackage=P1 (app); typeContainer=P1 (app); numberOfLinesOfCode=12 |
| T8 | [Exception](../entities/Exception.md) | sourceAnchor=S5; name=`JobException`; visibility=`package`; parentPackage=P1 (app); typeContainer=P1 (app); numberOfLinesOfCode=3 |
| T9 | [Class](../entities/Class.md) | name=`Object`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; visibility=`public`; isSynchronized=true; parentType=T7 (Job); declaredExceptions=[T8 (JobException)]; caughtExceptions=[T3 (IllegalStateException)]; thrownExceptions=[T8 (JobException)]; numberOfLinesOfCode=8; cyclomaticComplexity=2 (the `catch` is a branch); numberOfStatements=3 (`try`, `work();`, `throw`) |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`work`; signature=`work()`; visibility=`package`; parentType=T7 (Job); numberOfLinesOfCode=1; cyclomaticComplexity=1; numberOfStatements=0 |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`JobException`; signature=`JobException()`; visibility=`package`; parentType=T8 (JobException); numberOfLinesOfCode=1; cyclomaticComplexity=1; numberOfStatements=0 |
| V3 | [LocalVariable](../entities/LocalVariable.md) | sourceAnchor=S11; name=`e`; parentBehaviouralEntity=M1 (run()) (the catch parameter) |
| N1 | [AnnotationInstance](../entities/AnnotationInstance.md) | sourceAnchor=S9; annotatedEntity=M1 (run()); annotationType=T6 (Retry) |
| N2 | [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md) | sourceAnchor=S10; parentAnnotationInstance=N1 (@Retry on run); annotationTypeAttribute=V1 (times); value=`3` |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S12; typedEntity=V1 (times); declaredType=T4 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S13; typedEntity=V2 (reason); declaredType=T1 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S14; typedEntity=M1 (run()); declaredType=T5 (void) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S15; typedEntity=M2 (work()); declaredType=T5 (void) |
| E5 | [EntityTyping](../entities/EntityTyping.md) | sourceAnchor=S16; typedEntity=V3 (e); declaredType=T3 (IllegalStateException) |
| H1 | [Inheritance](../entities/Inheritance.md) | sourceAnchor=S17; subclass=T8 (JobException); superclass=T2 (Exception) |
| H2 | [Inheritance](../entities/Inheritance.md) | subclass=T7 (Job); superclass=T9 (Object) (implicit: no anchor) |
| I1 | [Invocation](../entities/Invocation.md) | sourceAnchor=S18; sender=M1 (run()); signature=`work()`; candidates=[M2 (work())] (no receiver) |
| I2 | [Invocation](../entities/Invocation.md) | sourceAnchor=S19; sender=M1 (run()); signature=`JobException()`; candidates=[M3 (JobException())] (no receiver) |
| R1 | [Reference](../entities/Reference.md) | sourceAnchor=S20; referencer=M1 (run()); referredEntity=T8 (JobException) (from `new JobException()`) |

### Source anchors

Every anchor has `encoding` `UTF-8`.

| id | [IndexedFileAnchor](../entities/IndexedFileAnchor.md) of | fileName | startPos | endPos |
|---|---|---|---|---|
| S1 | T6 (Retry) | `app/Retry.java` | 15 | 94 |
| S2 | V1 (times) | `app/Retry.java` | 45 | 56 |
| S3 | V2 (reason) | `app/Retry.java` | 62 | 92 |
| S4 | T7 (Job) | `app/Job.java` | 15 | 266 |
| S5 | T8 (JobException) | `app/Job.java` | 269 | 331 |
| S6 | M1 (run()) | `app/Job.java` | 38 | 243 |
| S7 | M2 (work()) | `app/Job.java` | 250 | 264 |
| S8 | M3 (JobException()) | `app/Job.java` | 312 | 329 |
| S9 | N1 (@Retry on run) | `app/Job.java` | 38 | 54 |
| S10 | N2 (times) | `app/Job.java` | 45 | 53 |
| S11 | V3 (e) | `app/Job.java` | 164 | 186 |
| S12 | E1 | `app/Retry.java` | 45 | 47 |
| S13 | E2 | `app/Retry.java` | 62 | 67 |
| S14 | E3 | `app/Job.java` | 80 | 83 |
| S15 | E4 | `app/Job.java` | 250 | 253 |
| S16 | E5 | `app/Job.java` | 164 | 184 |
| S17 | H1 | `app/Job.java` | 296 | 304 |
| S18 | I1 | `app/Job.java` | 139 | 144 |
| S19 | I2 | `app/Job.java` | 213 | 224 |
| S20 | R1 | `app/Job.java` | 213 | 224 |

Totals: 20 entities (without anchors), 10 associations, 20 source anchors.

## Unsettled

None.
