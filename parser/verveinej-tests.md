# VerveineJ's tests ported (#64), batches 1 and 2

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
| ImplicitVarBinding.testUniqForMethod | not applicable | tests VerveineJ's internal class ImplicitVarBinding (`@Disabled`) |
| ImplicitVarBinding.testDiffForMethods | not applicable | tests VerveineJ's internal class ImplicitVarBinding (`@Disabled`) |
| ImplicitVarBinding.testSefDiffSuper | not applicable | tests VerveineJ's internal class ImplicitVarBinding (`@Disabled`) |
| ImplicitVarBinding.testImplicitVariableProperties | documented difference | no typing on an ImplicitVariable: the type of `this` is the class of its method, of `super` the superclass (README, structural associations, EntityTyping; ImplicitVariable.md) |
| ImplicitVarBinding.testAccessesInvocationsFromParse | documented difference | 2 ImplicitVariables, VerveineJ 4: `createFamixEntity(..)` has no written `this` (README, members and variables), and no receiver (README, behavioural associations); Accesses 5 and 1 as VerveineJ |
| Lambdas.testLambdaTypedParameter | passes | `-alllocals` always on: lambda parameters are LocalVariables |
| Lambdas.testLambdaUnTypedParameter | passes | same; `t` typed `Object` |
| Lambdas.testLambdaNotAllLocals | not applicable | VerveineJ without `-alllocals` (`@Disabled`) |
| Lambdas.testNestedLambdasLocalVariables | documented difference | 3 LocalVariables (`collec`, `str`, `k`), VerveineJ 2 without `-alllocals`: README, members and variables |
| Lambdas.testAccessInDeclaration | passes | 15 Accesses |
| Lambdas.testLocalVariables | passes |  |
| Exceptions.testDeclaredExceptions | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testThrownExceptions | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testCaughtExceptions | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testGenericExceptions | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testExceptionCanHaveInnerEnumerationExcept | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testAnnotedExceptionCanExist | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testExceptionInDefineMethodAfterInnerException | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testSubException | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testExpressionInThrow | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testThrowingUnionTypeException | bug fixed | the run crashed on `import SuperAbstractException;` (no package, invalid): now named as written (README, #64 choices) |
| Exceptions.testStubExpressionInThrow | documented difference | no thrown exception, VerveineJ a stub `Throwable`: `throw getStubException();` has no type (README, structural associations, rules for expressions); also crashed |
| Exceptions.testLoadExceptionWithoutThrow | documented difference | an Exception: the JDK is always there, VerveineJ's `-jdkMode -1.7` has no RuntimeException (README, types and stubs) |
| Exceptions.testTransformNormalClassToException | bug fixed | same crash; the comment of the class is on the Exception from the start |
| Initializers.testNumberOfMethods | documented difference | 27 Methods, VerveineJ 28: no default constructors (Method.md, decision on #18), one Initializer per block (README, members and variables); not reconciled entity by entity; the stub constructor `HashSet()` of `new HashSet<>()` was a `<factory>` ParametricMethod (bug fixed) |
| Initializers.testNumberOfInitializers | documented difference | 10, VerveineJ 17 (8 are constructors there): blocks are separate Initializers (README, members and variables) |
| Initializers.testImplicitGenericInitializer | documented difference | 0, VerveineJ 1 (the default constructor): Method.md, decision on #18 |
| Initializers.testCreatedInitializerIsInRepository | not applicable | tests VerveineJ's EntityDictionary (`@Disabled`) |
| Initializers.testConstructors | documented difference | 6 Methods, VerveineJ 8 Initializers: no default constructor (Method.md, decision on #18); the two lists are not reconciled entity by entity; `isConstructor` is derived, the harness uses the name |
| Initializers.testInstanceInitializationBlocks | documented difference | 2, VerveineJ 1 (blocks merged): README, members and variables |
| Initializers.testStaticInitializationBlock | documented difference | 2, VerveineJ 1: same |
| Initializers.testClassWithInnerClass | documented difference | structural, not a count: the class holds only the `<Initializer>` of `ic`, VerveineJ also its default constructor (Method.md, decision on #18) |
| Initializers.testInnerClass | documented difference | 1 method, VerveineJ 2: no constructor of the anonymous class (Method.md, decision on #18) |
| Initializers.testInitializerOfClassUsedInStaticInitializer | documented difference | a constructor has no typing, VerveineJ typed it `void` (Method.md, decision on #18) |
| Initializers.testNotConfusingConstructorsWhenParsingInitializerFirst | passes |  |
| Initializers.testNotConfusingConstructorsWhenParsingInitializerSecond | passes |  |
| EntityTyping.testEntityTypingForVoidMethodsAreCorrectlyLinked | passes |  |
| EntityTyping.testEntityTypingForNonVoidMethodsAreCorrectlyLinked | documented difference | 3 EntityTypings, VerveineJ 4: the constructor has none (Method.md, decision on #18) |
| EntityTyping.testConstructorsDoNotHaveDeclaredType | documented difference | no typing at all, VerveineJ typed it `void` (Method.md, decision on #18) |
| EntityTyping.testArrayListConstructorEntityTypingShouldNotBeDupplicatedWithVoid | documented difference | one stub `ArrayList()` and no typing on it, VerveineJ one `void` typing (Method.md, decision on #18) |
| EntityTyping.testNoUnificationForSameNameInDifferentPackages | passes |  |
| EntityTyping.testOveloadedMethodsAreNotUnified | passes |  |
| EntityTyping.testOverriddenMethodsAreNotUnified | passes |  |
| CommentsMethod.testStartPosSourceAnchorMethod | documented difference | positions in bytes, VerveineJ in characters: +1 after the `é` of the file (IndexedFileAnchor.md) |
| CommentsMethod.testEndPosSourceAnchorMethod | documented difference | same |
| CommentsMethod.testSourceAnchorHasFile | documented difference | file name relative to the project root, VerveineJ the given path (IndexedFileAnchor.md) |
| CommentsMethod.testAllComments | passes | 16 |
| CommentsMethod.testInitializerComment | passes |  |
| CommentsMethod.testBlockCommentBeforeMethod | documented difference | positions in bytes (+1 after the `é`), IndexedFileAnchor.md; the comment is on the method as VerveineJ expects (README, annotations and comments: a comment that directly precedes a declaration) |
| CommentsMethod.testJavadocBeforeMethod | documented difference | positions in bytes (+1 after the `é`) |
| CommentsMethod.testLineCommentBeforeMethod | documented difference | positions in bytes (+1 after the `é`), IndexedFileAnchor.md; on the method as VerveineJ expects (README, annotations and comments) |
| CommentsMethod.testJavadocBeforeAttribute | passes |  |
| CommentsMethod.testBlockCommentAttribute | passes | the block comment before `y` is on it (README, annotations and comments: a comment that directly precedes a declaration) |
| CommentsMethod.testEmptyClassWithComment | passes |  |
| CommentsMethod.testAnnotationMemberContextIsPoppedBeforeNestedEnum | passes |  |
| CommentsMethod.testFieldInitializerLambdaLocalCommentIsPreservedWithoutAttributeComment | documented difference | the comment is on the attribute `task` that contains it, VerveineJ 0 (README, annotations and comments) |
| Annotations.testAnnotationSubClass | passes |  |
| Annotations.testClassAnnotation | passes |  |
| Annotations.testAnnotationOnInterface | passes |  |
| Annotations.testMethodAnnotation | passes |  |
| Annotations.testAttributeAnnotation | passes |  |
| Annotations.testAnnotParamIsClass | passes |  |
| Annotations.testAnnotationTypeFileAnchor | documented difference | file name relative to the project root, VerveineJ the given path (IndexedFileAnchor.md); positions as VerveineJ |
| Annotations.testAnnotationOnVar | passes |  |
| Annotations.testAnnotationCollectionOfString | documented difference | value `{ "signon", ... }` as written, VerveineJ normalised without the spaces (README, annotations and comments: gap vs AnnotationInstanceAttribute.md, moosetechnology/Famix#1163) |
| Annotations.testAnnotationType | passes |  |
| Annotations.testAnnotationInstanceAttribute | passes |  |
| Annotations.testAnnotationInstanceArrayOfOne | documented difference | value `{FirstInterceptorClass.class}` as written, VerveineJ without the braces (README, annotations and comments: gap vs AnnotationInstanceAttribute.md, moosetechnology/Famix#1163) |
| Annotations.testAnnotationInstanceEmptyArrayForValue | passes |  |
| Annotations.testAnnotationInstanceArray | passes |  |
| Annotations.testAnnotationInstanceEnumValue | passes |  |
| Generics.testBasicWildcard | documented difference | the argument is `Number`, VerveineJ a Wildcard entity (README, generics, Concretization) |
| Generics.testWildcardWithLowerBound | documented difference | same: `? super Number` is `Number` |
| Generics.testParametricEntityTyping | documented difference | no constructor of `E`, VerveineJ one invoked once (Method.md, decision on #18) |
| Generics.testParametricInheritance | passes |  |
| Generics.testParametricImplementation | passes |  |
| Generics.testStringComparableImplementation | passes |  |
| Generics.testParametricInvocation | passes |  |
| Generics.testTypeParameterAsConcreteType | passes |  |
| Generics.testParametericClass | passes |  |
| Generics.testParametricConstructor | documented difference | a plain Invocation of the constructor, VerveineJ a ParametricInvocation; the Concretization is on the ParametricReference (README, generics) |
| Generics.testTypeParameterAsType | passes |  |
| Generics.testMethodParameterTypes | passes |  |
| Generics.testTypeParameterInMethodParameter | passes |  |
| Generics.testIteratorIsParametricInterface | passes |  |
| Generics.testImplementationOfParametricInterface | passes |  |
| Generics.testTypeParameterInheritances | passes | also asserts the upper bound of `B extends String & Animal & Interface2` is `String` (README, generics) |
| Generics.testParametricReference | documented difference | 0 References and 1 EntityTyping, VerveineJ 1 ParametricReference: a cast is no Reference (README, behavioural associations) |
| Generics.testSparqlListenerBug | documented difference | signature `copyOf(Collection<? extends E>)`, VerveineJ `copyOf(delegates)` (README, behavioural associations) |

The sources of `jdk_import` (a `Toto` calling `String.length()`, minimal `java/lang/String.java` and `Object.java`) were written for
this port: VerveineJ reads its own from a directory outside its test resources.
