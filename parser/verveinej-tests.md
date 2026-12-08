# VerveineJ's tests ported (#64), batch 1

One row per test of VerveineJ's `fr.inria.verveine.extractor.java.VerveineJTest_<Class>`; the ported test is
`newervaine.verveinej.VerveineJ<Class>Test.<test>`. Status: passes, documented difference (the ported test asserts the
documented behaviour, with a comment saying what VerveineJ expected), bug fixed, bug open, not applicable.

| VerveineJ class.test | Status | Note |
| --- | --- | --- |
| ReferenceInstanceOf.testReferenceToString | documented difference | 0 References to String, VerveineJ 2 (a literal and `instanceof`: neither is a Reference): README, behavioural associations |
| ReferenceInstanceOf.testExistingException | passes | |
| TypeRecovery.testRecoveredParameterizedInterfaceCanBeImplementedByLocalClass | passes | sources declare `java.util.RecoveredInterface`, level 21 |
| Ser.testDeclaredExceptions | documented difference | 10 methods, VerveineJ 11: no default constructor entity (G17, README) |
| Ser.testCreateInheritanceForStubSuperInterface | passes | |
| Ser.testImplementStub | passes | |
| ClassProperties.testImplicitAbstractInterfaceMethodIsAbstract | passes | |
| ClassProperties.testExplicitAbstractInterfaceMethodIsAbstract | passes | |
| ClassProperties.testInterfaceMethodWithBodyIsNotAbstract | passes | |
| ClassProperties.testImplicitAbstractInterfaceMethodDefaultVisibilityIsPublic | passes | |
| ClassProperties.testExplicitAbstractInterfaceMethodDefaultVisibilityIsPublic | passes | |
| ClassProperties.testInterfaceMethodWithBodyDefaultVisibilityIsPublic | passes | |
| Inner.testNumberOfClass | bug fixed | crashed on the invalid `private myMethod()` (now built from its declaration); then 9 classes, 0 interfaces, 5 stubs, VerveineJ 10, 4, 6: no stub for the supertypes of `Long` (README, types and stubs) |
| Inner.testAnonymousClassArePatateAndCanard | bug fixed | same crash |
| Inner.testInvocationsOfPatateAndCanardConstructor | bug fixed | crash, and `new Canard(..) { }` of an unresolved type gave no Invocation; now 2 (`Canard(Patate)`, `Patate()`: signature of the stub constructor, Invocation.md), VerveineJ 4 (also default constructors: G17) |
| Inner.testMyMethodHasLocalVariableTest | bug fixed | crash; `myMethod`, `AClass` with `i`, `j`, and `test` typed by it, as VerveineJ expects |
| ClassRef.testHasRefToExternalClass | documented difference | 3 References, VerveineJ 5: cast and instanceof are not References (README, behavioural associations) |
| ClassRef.testReferenceThroughClassAttribute | passes | |
| ClassRef.testReferenceThroughStaticAttribute | passes | |
| ClassRef.testReferenceThroughStaticMethod | passes | |
| ClassRef.testReferenceThroughCast | documented difference | no Reference (README, behavioural associations) |
| ClassRef.testReferenceThroughInstanceof | documented difference | no Reference (README, behavioural associations) |
| AssociationSourceAnchors.testAnchorAssocAddsSourceAnchorsToInheritanceImplementationAndEntityTyping | passes | anchored without an option |
| AssociationSourceAnchors.testDefaultAnchorsDoNotAddSourceAnchorsToAssociations | not applicable | VerveineJ's `-anchor` option; the associations are always anchored (`@Disabled`) |
| JavaNewFeature.testRecordsAreFinalClasses | documented difference | a record has no entity (decision on #19) |
| JavaNewFeature.testRecordConstructor | documented difference | same |
| JavaNewFeature.testRecordsHasPrivateFinalAttributes | documented difference | same |
| JavaNewFeature.testRecordComment | documented difference | same: no Comment either |
| JavaNewFeature.testColonColonCreatesInvocation | documented difference | `this::printIt` is no Invocation (Invocation.md, method references) |
| ArrayTypes.testLoadArrayAttributeCreatesJavaLangArrayClass | documented difference | no `Array` class: an array is typed by its element type (README, EntityTyping; PrimitiveType.md) |
| ArrayTypes.testArrayAttributeIsParametric | documented difference | plain EntityTyping to `Object` |
| ArrayTypes.testArrayAttributeTypeParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayParameterTypeParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayReturnTypeParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayReturnTypeAtEndParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayVarArgParameterTypeParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayLocalTypeParameterIsBoundToObject | documented difference | same |
| ArrayTypes.testArrayInStaticInitializerTypeParameterIsBoundToObject | documented difference | same |
| JWSBasic.testBelongsTo | passes | |
| JWSBasic.testMethodAndClassSourceAnchor | passes | |
| JWSBasic.testJavaCore | passes | |
| JWSBasic.testSystemClass | passes | |
| JWSBasic.testPrimitiveTypes | passes | |
| JWSBasic.testEntitiesNumber | documented difference | 6 AnnotationTypes, VerveineJ 5: the unused import `javax.jws.WebResult` gives a stub (new README choice) |
| JWSBasic.testAnnotation | documented difference | packages are nested (Package.md): `javax.jws`, `javax.jws.soap`, checked by their parents |
| JDKImport.testReferenceToJavaLangClassIsStubWithoutJDK | passes | |
| JDKImport.testLoadOurJDKStringClass | passes | |
| JDKImport.testLoadOurJDKObjectClass | passes | |
| JDKImport.testHasRefToExternalClassLoadingStringFirst | passes | `--java 1.7` (VerveineJ `-jdkMode -1.7`); files are read in path order |
| JDKImport.testHasRefToExternalClassLoadingStringSecond | passes | same |
| JDKImport.testHasSuperclassRefToOurObject | passes | same |

The sources of `jdk_import` (a `Toto` calling `String.length()`, minimal `java/lang/String.java` and `Object.java`) were written for
this port: VerveineJ reads its own from a directory outside its test resources.
