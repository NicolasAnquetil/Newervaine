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

Conventions: see [README](README.md). References between rows are `id (name)`. Global choices: anchor ranges follow a provisional convention (GAP-1); `encoding` is not written (GAP-4); associations carry no anchor (GAP-2); packages carry no anchor (GAP-3); one entity per type (GAP-5); no SourceLanguage entity (GAP-6); stub properties limited to what the use shows (GAP-7).

### Entities

| id | entity | properties (non-default) |
|---|---|---|
| P1 | [Package](../entities/Package.md) | name=`app` |
| P2 | [Package](../entities/Package.md) | name=`java`; isStub=true |
| P3 | [Package](../entities/Package.md) | name=`lang`; isStub=true; parentPackage=P2 (java) |
| T1 | [Class](../entities/Class.md) | name=`String`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T2 | [Exception](../entities/Exception.md) | name=`Exception`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang); entity type: GAP-15 |
| T3 | [Exception](../entities/Exception.md) | name=`IllegalStateException`; isStub=true; parentPackage=P3 (lang); typeContainer=P3 (lang) |
| T4 | [PrimitiveType](../entities/PrimitiveType.md) | name=`int`; isStub: GAP-9 |
| T5 | (entity class not named by the docs) | name=`void`; entity type and isStub: GAP-10 |
| T6 | [AnnotationType](../entities/AnnotationType.md) | sourceAnchor=S1; name=`Retry`; visibility=`public`; parentPackage=P1 (app); annotationTypesContainer=P1 (app) (`typeContainer` answers the same entity) |
| V1 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S2; name=`times`; parentType=T6 (Retry) |
| V2 | [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md) | sourceAnchor=S3; name=`reason`; parentType=T6 (Retry); default value `"none"`: GAP-16 |
| T7 | [Class](../entities/Class.md) | sourceAnchor=S4; name=`Job`; visibility=`public`; parentPackage=P1 (app); typeContainer=P1 (app); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| T8 | [Exception](../entities/Exception.md) | sourceAnchor=S5; name=`JobException`; parentPackage=P1 (app); typeContainer=P1 (app); numberOfLinesOfCode: UNSETTLED: see [metrics](../metrics.md) open question |
| M1 | [Method](../entities/Method.md) | sourceAnchor=S6; name=`run`; signature=`run()`; visibility=`public`; isSynchronized=true; parentType=T7 (Job); declaredExceptions=[T8 (JobException)]; caughtExceptions=[T3 (IllegalStateException)]; thrownExceptions=[T8 (JobException)]; stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M2 | [Method](../entities/Method.md) | sourceAnchor=S7; name=`work`; signature=`work()`; parentType=T7 (Job); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| M3 | [Method](../entities/Method.md) | sourceAnchor=S8; name=`JobException`; signature=`JobException()`; parentType=T8 (JobException); stored metrics: UNSETTLED: see [metrics](../metrics.md) open question |
| N1 | [AnnotationInstance](../entities/AnnotationInstance.md) | sourceAnchor=S9; annotatedEntity=M1 (run()); annotationType=T6 (Retry) |
| N2 | [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md) | parentAnnotationInstance=N1 (@Retry on run); annotationTypeAttribute=V1 (times); value: UNSETTLED: see [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md) open question; sourceAnchor: GAP-17 |

### Associations

| id | association | properties (non-default) |
|---|---|---|
| E1 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V1 (times); declaredType=T4 (int) |
| E2 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=V2 (reason); declaredType=T1 (String) |
| E3 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M1 (run()); declaredType=T5 (void) |
| E4 | [EntityTyping](../entities/EntityTyping.md) | typedEntity=M2 (work()); declaredType=T5 (void) |
| H1 | [Inheritance](../entities/Inheritance.md) | subclass=T8 (JobException); superclass=T2 (Exception) |
| I1 | [Invocation](../entities/Invocation.md) | sender=M1 (run()); receiver: GAP-12; signature=`work()`; candidates=[M2 (work())] |
| I2 | [Invocation](../entities/Invocation.md) | sender=M1 (run()); receiver: GAP-13; signature=`JobException()`; candidates=[M3 (JobException())] |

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
11. **GAP-11**: Whether a constructor has no `typing` or a typing to a type named `void`; the docs accept both. No typing written here. Missing from: [Method](../entities/Method.md).
12. **GAP-12**: The `receiver` of an invocation without explicit receiver such as `work()` (the implicit variable `this`? unset?). Missing from: [Invocation](../entities/Invocation.md), [TInvocation](../traits/TInvocation.md).
13. **GAP-13**: The `receiver` of an invocation `new B()` of a constructor (the class B? unset?). Missing from: [Invocation](../entities/Invocation.md).
14. **GAP-14**: Whether the package `java.lang` is one Package named `java.lang` or a Package `lang` whose `parentPackage` is the Package `java`; this example nests (reading of `name` as the basic name and of `mooseNameOn:`), with `isStub` true on each level. Missing from: [Package](../entities/Package.md) (it offers `parentPackage` but never says how a dotted package name is split).
15. **GAP-15**: Whether a stub is an `Exception` entity (the Throwable subclass test needs library knowledge the analysed source may not give, as for `IllegalStateException`) or a plain Class. Missing from: [Exception](../entities/Exception.md), [TCanBeStub](../traits/TCanBeStub.md).
16. **GAP-16**: Where the default value of an annotation element is stored: no property (stated in the docs), so it is lost. Missing from: [AnnotationTypeAttribute](../entities/AnnotationTypeAttribute.md).
17. **GAP-17**: Whether an AnnotationInstanceAttribute has a `sourceAnchor` and its range (`times = 3`? `3`?); none written. Missing from: [AnnotationInstanceAttribute](../entities/AnnotationInstanceAttribute.md).
18. **GAP-18**: Whether an AnnotationInstance's anchor covers the `@` and the parentheses; here `@Retry(times = 3)` (also: the annotated Method's anchor is written to start at the annotation, per the provisional convention). Missing from: [AnnotationInstance](../entities/AnnotationInstance.md).
19. **GAP-19**: The catch parameter `e` of `catch (IllegalStateException e)`: which entity (Parameter, LocalVariable) and container; none written (`caughtExceptions` lists types, not variables). Missing from: [Parameter](../entities/Parameter.md), [LocalVariable](../entities/LocalVariable.md).
20. **GAP-20**: Whether `JobException()` implicitly calls `super()` (an Invocation to the stub constructor `Exception()`), and whether `throw new JobException()` adds anything beyond the Invocation and `thrownExceptions`; none written. Missing from: [Invocation](../entities/Invocation.md), [TWithExceptions](../traits/TWithExceptions.md).
