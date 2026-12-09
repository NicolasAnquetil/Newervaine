# VerveineJ's tests ported (#64), batches 1, 2 and 3

## Summary (all three batches)

246 tests of VerveineJ's 22 test classes, one row each: 121 pass, 83 documented differences, 17 bugs fixed, 0 bugs open, 25 not applicable.

Parser bugs fixed thanks to the port (one commit each, except the last; the rule test is in the matching `*RulesTest`):
- an invalid method declaration (`private myMethod()`, no return type) crashed the run: its Method is built from the declaration (Inner);
- the call-site signature of an anonymous class argument (`f(new Patate() { })`) is named by its supertype (Inner);
- an unresolved type imported by a simple name (invalid `import Name;`) is named from the import (batch 2);
- the library constructor of a diamond creation JDT cannot infer is invoked (batch 2);
- a comment that directly precedes a declaration is attached to it (batch 2);
- the name of an invalid `import static Foo;` is the imported type (batch 2).

- an anonymous class JDT gives no binding (the diamond of an unresolved type, `new LinkedHashMap<>() {{ }}`; a `throw new X() { }` in a lambda cast to an unresolved type) crashed the run with a NullPointerException: it is now one entity found by its declaration node, `_Anonymous(<written supertype>)`, whose members and associations are built as usual (AdHoc.testJunit5Bug1, testJunit5Bug2).

No parser bug is open.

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
| LanModel.testBelongsTo | passes | |
| LanModel.testMethodAndClassSourceAnchor | passes | |
| LanModel.testJavaCore | passes | |
| LanModel.testSystemClass | passes | |
| LanModel.testSourceLanguage | passes | |
| LanModel.testPrimitiveTypes | passes | |
| LanModel.testEntitiesNumber | documented difference | 15 classes, 1 interface, 6 packages, 10 inheritances, 48 methods, 54 invocations, 77 accesses, 2 local variables, no ParametricInterface (VerveineJ: counts from the JDK supertypes of the library types, the stub constructor and the Invocation of the anonymous class, 45 accesses without the parameters and locals, 0 local variables): README, types and stubs; behavioural associations; members and variables |
| LanModel.testClassProperties | passes | |
| LanModel.testAnonymous | documented difference | 1 method, VerveineJ 2 (a stub constructor): no constructor entity for an anonymous class (README, behavioural associations; G17); the Accesses to its parameter and local variable are counted (README, behavioural associations) |
| LanModel.testStubPackages | passes | |
| LanModel.testEntitiesWithoutKeyAreDuplicated | not applicable | tests VerveineJ's EntityDictionary (`@Disabled`) |
| LanModel.testNamedEntities | not applicable | tests VerveineJ's EntityDictionary (`@Disabled`) |
| LanModel.testInheritance | documented difference | no `previous` / `next` between Inheritance and Implementation (README, structural associations) |
| LanModel.testMethodProperties | documented difference | a constructor is a Method, never an Initializer (Method.md, decision on #18): VerveineJ checked `getIsConstructor` on its Initializers |
| LanModel.testFieldType | passes | |
| LanModel.testStubs | passes | |
| LanModel.testParameter | passes | |
| LanModel.testImplicitVar | passes | |
| LanModel.testInvocation | documented difference | the unqualified call `id()` has no receiver, VerveineJ `this` (README, behavioural associations, Invocation); no `previous` / `next` chain (README, structural associations) |
| LanModel.testAccess | documented difference | the accessor of a field initializer is an Initializer (a Method subclass), VerveineJ a Method (Initializer.md); also 3 Accesses to `output`'s parameter and local `i`, VerveineJ none (README, behavioural associations) |
| LanModel.testSourceAnchors | documented difference | Node starts at `public class`, VerveineJ at its Javadoc (docs/entities/IndexedFileAnchor.md: a declaration starts at its first modifier); the attribute `originator` is anchored on `private Node originator;`, VerveineJ on its name; file names relative to the project root |
| LanModel.testModifiers | documented difference | the `<Initializer>` has no visibility, VerveineJ private (README, members and variables) |
| LanModel.testMetric | passes | |
| LanModel.testAnnotation | passes | |
| AdHoc.testClassImplementfullyQualifiedName | passes | |
| AdHoc.testSeveralFieldsOneInit | passes | |
| AdHoc.testCharTypeReference | documented difference | a plain Reference to `char`, VerveineJ a ParametricReference to `Array` with `char` (README, EntityTyping: an array is its element type) |
| AdHoc.testJunit5Bug1 | bug fixed | crash (NullPointerException) on an anonymous class JDT gives no binding (`throw new X() { }` in a lambda cast to an unresolved type): now built from its declaration (README, types and stubs) |
| AdHoc.testJunit5Bug2 | bug fixed | same crash for the diamond `new LinkedHashMap<>() {{ }}` of an unresolved type |
| AdHoc.testClassConvertionToException | not applicable | tests VerveineJ's EntityDictionary.asException (`@Disabled`) |
| AdHoc.testUnresolvedDeclaration | passes | |
| AdHoc.testInvocationOfOwnMethodWithUnresolvedTypes | passes | |
| AdHoc.testConstructorInvocations | documented difference | signatures of the invoked constructors (`JFrame(String)`, `DefaultConstructor(String)`, `Book(String, String)`), VerveineJ the call as written (Invocation.md, decision on #18); `super(why)` is invalid and resolves to `Object()` |
| AdHoc.testNoReferenceOnNew | documented difference | 2 References (`new DefaultConstructor()`, `new JFrame(..)`), VerveineJ 0 (its issue 109): `new X()` is a Reference to X (Reference.md, decision on #18; README, behavioural associations) |
| AdHoc.testNoReferenceOnNewInArgument | documented difference | 1 Reference, VerveineJ 0 (same); 1 Invocation, VerveineJ 2: NewArgument has no declared constructor, no default constructor entity (G17), signature `consume(Object)` |
| AdHoc.testDeclaredTypeOfExternalEnum | passes | |
| AdHoc.testStubConstructor | passes | |
| AdHoc.testStubContainerAreNotEmpty | documented difference | the stub ArrayList has a parentPackage as well as a typeContainer, VerveineJ no parentPackage (README, types and stubs, decision on #18) |
| AdHoc.testDictionary | documented difference | 8 methods, VerveineJ 9: VerveineJ's ninth entity is not identified; the source declares 2 constructors and 6 methods |
| AdHoc.testStaticMembers | passes | |
| AdHoc.testUnknownMethod | documented difference | `mapBind.uniplementedMethod(..)` does not exist in Map (invalid source) and gives no stub, VerveineJ the stub `uniplementedMethod(?,?)` (README, behavioural associations, stubs) |
| AdHoc.testClassWithNoBindingButCanBeIdentifiedAsException | passes | |
| AdHoc.testClassVar | documented difference | `ImplicitVariable.class` is a Reference, not an Access to a `class` attribute; 12 Accesses, only `mapBind` of an attribute, VerveineJ 2 (README, behavioural associations) |
| AdHoc.testImplicitVarType | passes | |
| AdHoc.testArrayListMatthias | documented difference | 5 classes, 1 interface, 1 parametric class and interface, VerveineJ the JDK supertypes of the library types and an `Array` class (README, types and stubs; EntityTyping) |
| AdHoc.testMethodLocalVariableArgumentTypes | passes | |
| AdHoc.testMethodReturnArgumentTypes | passes | |
| AdHoc.testEnumDecl | documented difference | 9 methods in Planet, VerveineJ 10: no `values()` (README, behavioural associations) |
| AdHoc.testEnumValues | passes | |
| AdHoc.testEnumAsVariableType | passes | |
| AdHoc.testAccessInCase | passes | |
| AdHoc.testEnumAccess | documented difference | no method `values` in Planet, so none of its 2 incoming Invocations (README, behavioural associations) |
| AdHoc.testReadWriteAccess | passes | |
| AdHoc.testStaticInitializationBlock | documented difference | the static block of Card has 2 outgoing Invocations, VerveineJ 4: `Suit.values()`, `Rank.values()` are none (README, behavioural associations) |
| AdHoc.testStaticInitializationBlockNewString | passes | |
| AdHoc.testCastInEnumInitialization | documented difference | the Reference is the one of `new String(..)` (a Class), VerveineJ the cast type CharSequence: a cast is no Reference (README, behavioural associations) |
| AdHoc.testInvocationInEnumInitialization | documented difference | signature `String(String)`, VerveineJ `String("whatever")` (Invocation.md, decision on #18) |
| AdHoc.testWrongMethodOwner | passes | |
| AdHoc.testModifiers | passes | |
| AdHoc.testMultipleSignatures | passes | |
| AdHoc.testInvokSelfNoBinding | passes | |
| AdHoc.testInstanceOf | documented difference | 1 Reference (`Planet`), VerveineJ 2 with IOException: `instanceof` is no Reference (README, behavioural associations) |
| AdHoc.testPublicStaticInnerClass | passes | |
| AdHoc.testSuperConstructorInvocation | documented difference | the stub constructor is `ArrayList`, VerveineJ `ArrayList<String>` (a constructor is named after its class, README, members and variables) |
| AdHoc.testSuperConstructorInvocationOfStub | documented difference | 1 `callingSuper`, VerveineJ 2: `super.callingSuper()` does not exist in ArrayList (invalid source) and gives no stub (README, behavioural associations, stubs) |
| AdHoc.testMethodModifiers | passes | |
| AdHoc.testAttributeModifiers | passes | |
| AdHoc.testCreateInheritanceForStubSuperInterface | passes | |
| AdHoc.testReferencedExceptionInCatch | passes | |
| AdHoc.testDeclaredAndDefinedInterfaceMethods | passes | |
| AdHoc.testOwnerOfObjectIsNotAlwaysJavaLang | passes | |
| AdHoc.testInvocationReceiverCanBeATextBlock | passes | |
| AdHoc.testEnumValuesHaveTheRightTypingOfMethodParamaters | passes | |
| AdHoc.testNativeMethodIsNotAbstract | passes | |
| AdHoc.testNativeMethodOverride | passes | VerveineJ's last assertion compared `toString()` with "Override" (always false); asserts what its comment says: the method carries @Override |
| AdHoc.testAbstractMapStubIsNotDuplicated | passes | |
| AdHoc.testSameNameStubsWithDifferentPackagesShouldNotBeMerged | passes | |
| Configuration.testChangeOutputFilePath | passes | `-o` is `--output`; no default output file |
| Configuration.testValidMSEFormat | passes | `-format mse` is `--format mse` |
| Configuration.testChangeOutputFormat | passes | |
| Configuration.testNotAlllocals | not applicable | VerveineJ builds no local variable without `-alllocals`; here all are built (README, members and variables) (`@Disabled`) |
| Configuration.testAlllocals | passes | without option: local variables are always built |
| Configuration.testAlllocalsKeepsControlFlowVariableTypes | passes | without option |
| Configuration.testUnresolvedTypeStubsAreContainedByPackage | documented difference | no container for the stub of `List` written by its simple name without import, VerveineJ the default package (README, types and stubs, unresolved types) |
| Configuration.testEncodingUTF8 | not applicable | VerveineJ's `-encoding` (`@Disabled`) |
| Configuration.testEncodingMissing | not applicable | same |
| Configuration.testEncodingWrong | not applicable | same |
| Configuration.testModuleRootUsesParentAsJDTSourcePath | passes | the source path VerveineJ's options compute is not checked (internal); the class `One` is found |
| Configuration.testOpenJDKModuleRootUsesModulesDirectoryAsJDTSourcePath | passes | same, `OpenJDKOne` |
| Configuration.testParseFailsWhenJDTAcceptsNoSelectedSources | not applicable | VerveineJ's parser internals (`@Disabled`) |
| Configuration.testLenientParseExportsAcceptedASTsAfterJDTFailure | not applicable | VerveineJ's lenient mode (`@Disabled`) |
| Configuration.testStrictParseFailsAfterJDTFailure | not applicable | VerveineJ's `-strict` (`@Disabled`) |
| Configuration.testCommentsAnchorWithoutOption | documented difference | the content is never written (Moose 14 has no such property, #68), VerveineJ set it only with `-commenttext`; the anchor is always set (README, annotations and comments) |
| Configuration.testCommentsTextWithOption | documented difference | the anchor is always set, VerveineJ none with `-commenttext`; the text is checked on the anchor, the content is never written (#68) (README, annotations and comments) |
| Configuration.testClassDeclsInExpr | passes | without `-alllocals` |
| Configuration.testAlllocalsAndInitializerAndField | passes | without `-alllocals` |
| Configuration.testAnchorsAssoc | documented difference | an Access is anchored on the variable name (`printer`, 589-595), VerveineJ on `this.printer` (584-595) (README, behavioural associations, Access); the Invocation anchor is the same; `-anchor assoc` is always on |
| Configuration.testExcludepath | not applicable | VerveineJ's `-excludepath` (`@Disabled`) |
| Configuration.testFormatAndIncrementalIncompatibility | not applicable | VerveineJ's `-i` (`@Disabled`) |
| Configuration.testStrictModeIsFalseByDefault | not applicable | VerveineJ's `-strict` (`@Disabled`) |
| Configuration.testStrictModeTrueWhenSet | not applicable | same |
| Configuration.testUseMissingPackageModeIsFalseByDefault | not applicable | VerveineJ's `-useMissingPackage` (`@Disabled`) |
| Configuration.testUseMissingPackageModeTrueWhenSet | not applicable | same |
| Configuration.testStubsAreClassifiedInMissingPackageWhenUseMissingPackageOptionIsActivated | not applicable | `-useMissingPackage` and VerveineJ's StubMethodContainer class (`@Disabled`) |
| Configuration.testStubsAreClassifiedInDefaultPackageWhenUseMissingPackageOptionIsDeactivated | not applicable | VerveineJ's StubMethodContainer class (`@Disabled`) |
| Configuration.testNoDuplicatedStubContainersAreCreated | not applicable | same |

The sources of `jdk_import` (a `Toto` calling `String.length()`, minimal `java/lang/String.java` and `Object.java`) were written for
this port: VerveineJ reads its own from a directory outside its test resources.
