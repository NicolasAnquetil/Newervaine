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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (G1); `encoding` is not written (G4); associations carry no anchor (G2); packages carry no anchor (G3); one entity per type (G5); no SourceLanguage entity (G6); stub properties limited to what the use shows (G7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`app` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T2 | [Exception](../entities/Exception.md) | name=`Exception`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T3 | [Exception](../entities/Exception.md) | name=`IllegalStateException`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity kind: G12 |
| T4 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: G14 |
| T5 | (entity class not named by the docs) | name=`void`; entity type and isStub: G29 |
| T6 | [AnnotationType](../entities/AnnotationType.md) | sourceAnchor=S1; name=`Retry`; visibility=`public`; parentPackage=P1 (app); annotationTypesContainer=P1 (app) (`typeContainer` answers the same entity) |
| V1 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S2; name=`times`; parentType=T6 (Retry) |
| V2 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S3; name=`reason`; parentType=T6 (Retry); default value `"none"`: G32 |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Job`; visibility=`public`; parentPackage=P1 (app); typeContainer=P1 (app); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Exception](../entities/Exception.md) | sourceAnchor=S5; name=`JobException`; parentPackage=P1 (app); typeContainer=P1 (app); visibility=`package`; numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; visibility=`public`; isSynchronized=true; parentType=T7 (Job); declaredExceptions=[T8 (JobException)]; caughtExceptions=[T3 (IllegalStateException)]; thrownExceptions=[T8 (JobException)]; stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`work`; signature=`work()`; visibility=`package`; parentType=T7 (Job); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`JobException`; signature=`JobException()`; visibility=`package`; parentType=T8 (JobException); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| N1 | [AnnotationInstance](../entities/AnnotationInstance.md) | sourceAnchor=S9; annotatedEntity=M1 (run()); annotationType=T6 (Retry) |
| N2 | [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md) | parentAnnotationInstance=N1 (@Retry on run); annotationTypeAttribute=V1 (times); value: UNSETTLED: see [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md) open question; sourceAnchor: G33 |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V1 (times); declaredType=T4 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V2 (reason); declaredType=T1 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M1 (run()); declaredType=T5 (void) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (work()); declaredType=T5 (void) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T8 (JobException); superclass=T2 (Exception) |
| I1 | [Invocation](../entities/Invocation.md) | sender=M1 (run()); receiver: G30; signature=`work()`; candidates=[M2 (work())] |
| I2 | [Invocation](../entities/Invocation.md) | sender=M1 (run()); receiver: G31; signature=`JobException()` (format: G15); candidates=[M3 (JobException())] |

### Source anchors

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

Totals: 18 entities (without anchors), 7 associations, 9 source anchors.

## Unsettled

- [metrics](../metrics.md): stored metric `numberOfLinesOfCode` (what it counts is an open question); it is left out of every entity row, and shown as a marker only on Class and Method rows
- [metrics](../metrics.md): stored metrics `numberOfLinesOfCode`, `numberOfStatements`, `numberOfConditionals`, `cyclomaticComplexity` (what they count is an open question); they are left out of every Method row
- [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md): the format of `value` (for `times = 3`, and for nested annotations, arrays, enum constants, class literals); left out.

## Gaps found

Gaps hit by this example (descriptions and missing pages: [README](README.md#gaps-found-by-the-examples)): G1, G2, G3, G4, G5, G6, G7, G8, G10, G12, G13, G14, G15, G29, G30, G31, G32, G33, G34, G35, G36.
