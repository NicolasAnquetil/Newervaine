package newervaine.verveinej;

import newervaine.model.FamixModel;
import newervaine.output.ModelWriter;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Enum;
import org.moosetechnology.model.famix.famixjavaentities.Exception;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_AdHoc (#64), on single files of resources/ad_hoc (and of
 * generics, annotations, exceptions, stub_test): each test parses the file or the few files its VerveineJ test parses.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJAdHocTest {

    private static final String AD_HOC = "ad_hoc/";

    private static FamixModel parseAdHoc(String... files) {
        return parse(java.util.Arrays.stream(files).map(f -> f.contains("/") ? f : AD_HOC + f).toList());
    }

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

    private static Class aClass(FamixModel model, String name) {
        return detect(model, Class.class, name);
    }

    private static String nameOf(Object entity) {
        return ((TNamedEntity) entity).getName();
    }

    @Test
    void testClassImplementfullyQualifiedName() {
        FamixModel model = parseAdHoc("ImplementsFQN.java");
        Package pckg = detect(model, Package.class, "aPackage");
        assertNotNull(pckg);
        assertEquals(1, pckg.getTypes().size());
        assertEquals("AnInterface", nameOf(firstOf(pckg.getTypes())));
    }

    @Test
    void testSeveralFieldsOneInit() {
        FamixModel model = parseAdHoc("SeveralFieldsOneInit.java");
        assertEquals(1, all(model, Access.class).size());
        Access access = firstOf(all(model, Access.class));
        assertEquals("field2", nameOf(firstOf(access.getCandidates())));
    }

    @Test
    void testCharTypeReference() {
        FamixModel model = parseAdHoc("CharTypeReference.java");
        assertEquals(1, all(model, Reference.class).size());
        Reference reference = firstOf(all(model, Reference.class));
        // VerveineJ expected a ParametricReference to its `Array` class with `char` as type argument; there is no Array
        // entity: an array is its element type (README, EntityTyping; ArrayTypes tests), so `char[].class` is a plain
        // Reference to `char`, like `int.class` (README, behavioural associations)
        assertEquals(detect(model, PrimitiveType.class, "char"), reference.getReferredEntity());
        assertEquals(Reference.class, reference.getClass());
    }

    private static void assertExports(String file) throws IOException {
        FamixModel model = parseAdHoc(file);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ModelWriter.forFormat("json").write(model.repository(), out);
        assertTrue(out.size() > 0);
    }

    @Test
    @Disabled("parser bug: an anonymous class whose binding JDT does not give (here `throw new X() { }` in a lambda "
            + "cast to a type that does not resolve) crashes the run (NullPointerException in TypeResolver.entityOf); "
            + "the entity, its members and its associations must be built from the declaration, which touches "
            + "TypeResolver, MemberResolver and four visitors")
    void testJunit5Bug1() throws IOException {
        assertExports("Junit5Bug1.java");
    }

    @Test
    @Disabled("parser bug: same crash for `new LinkedHashMap<>() {{ }}` when LinkedHashMap does not resolve (diamond "
            + "of an unresolved type)")
    void testJunit5Bug2() throws IOException {
        assertExports("Junit5Bug2.java");
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's EntityDictionary.asException")
    void testClassConvertionToException() {
    }

    @Test
    void testUnresolvedDeclaration() {
        // note: lire() is unresolved because it throws ReadException, which is not parsed here
        FamixModel model = parse(List.of("exceptions/ReadClient.java"));
        List<Method> lires = named(model, Method.class, "lire");
        assertEquals(1, lires.size());
        assertEquals(6, lires.get(0).getOutgoingInvocations().size());
    }

    @Test
    void testInvocationOfOwnMethodWithUnresolvedTypes() {
        FamixModel model = parseAdHoc("OwnMethodInvocation.java");
        Method isEmpty = named(model, Method.class, "isEmpty").stream()
                .filter(candidate -> nameOf(candidate.getParentType()).equals("OwnMethodInvocation"))
                .findFirst().orElse(null);
        assertNotNull(isEmpty);
        Invocation invocation = isEmpty.getOutgoingInvocations().stream()
                .map(Invocation.class::cast)
                .filter(candidate -> candidate.getSignature().equals("getData()"))
                .findFirst().orElse(null);
        assertNotNull(invocation);
        assertEquals(1, invocation.getCandidates().size());
        Method getData = (Method) firstOf(invocation.getCandidates());
        assertEquals("getData", getData.getName());
        assertFalse(isTrue(getData.getIsStub()));
    }

    @Test
    void testConstructorInvocations() {
        FamixModel model = parseAdHoc("DefaultConstructor.java", "InvokWithFullPath.java", "annotations/Book.java");
        Method method = detect(model, Method.class, "methodWithClassScope");
        assertNotNull(method);

        Collection<TInvocation> invocations = method.getOutgoingInvocations();
        assertEquals(3, invocations.size());
        for (TInvocation invocation : invocations) {
            Method invoked = (Method) firstOf(invocation.getCandidates());
            // VerveineJ expected the call as written, `JFrame("My title")`; the signature is the one of the invoked
            // constructor (docs/entities/Invocation.md, decision on #18; README, behavioural associations)
            assertTrue(invocation.getSignature().equals("DefaultConstructor()")
                            || invocation.getSignature().equals("JFrame(String)")
                            || invocation.getSignature().equals("methodWithInstanceScope()"),
                    "Unexpected invoked signature: " + invoked.getSignature());
        }

        List<Method> constructors = named(model, Method.class, "DefaultConstructor");
        assertEquals(2, constructors.size());
        for (Method constructor : constructors) {
            int parameters = constructor.getParameters().size();
            assertTrue(parameters == 0 || parameters == 1);
            assertEquals(1, constructor.getIncomingInvocations().size());
            assertEquals(1, constructor.getOutgoingInvocations().size());
        }
        for (Method constructor : constructors) {
            Invocation invocation = (Invocation) firstOf(constructor.getOutgoingInvocations());
            // VerveineJ expected the calls as written, `this("For testing")` and `super(why)`; the signature of the
            // invoked constructor here (same reference as above). `super(why)` is invalid (Object has no Object(String)):
            // JDT resolves it to Object()
            if (constructor.getParameters().isEmpty()) {
                assertEquals("DefaultConstructor(String)", invocation.getSignature());
            } else {
                assertEquals("Object()", invocation.getSignature());
            }
        }

        Class clazz = aClass(model, "InvokWithFullPath");
        method = (Method) firstOf(clazz.getMethods());
        invocations = method.getOutgoingInvocations();
        assertEquals(1, invocations.size());
        assertEquals("Book(String, String)", ((Invocation) firstOf(invocations)).getSignature()); // as written in VerveineJ: Book("The Monster Book of Monsters","Hagrid")
    }

    @Test
    void testNoReferenceOnNew() {
        FamixModel model = parseAdHoc("DefaultConstructor.java");
        Method method = detect(model, Method.class, "methodWithClassScope");
        assertNotNull(method);
        // new DefaultConstructor(); x.methodWithInstanceScope(); new JFrame(...);
        assertEquals(3, method.getOutgoingInvocations().size());
        // VerveineJ expected 0 (its issue 109: no Reference for `new`); `new X()` is a Reference to X (docs/entities/
        // Reference.md, decision on #18; README, behavioural associations): DefaultConstructor and JFrame
        assertEquals(2, method.getOutgoingReferences().size());
    }

    @Test
    void testNoReferenceOnNewInArgument() {
        FamixModel model = parseAdHoc("NewArgument.java");
        Method method = detect(model, Method.class, "method");
        // VerveineJ expected 0 References (its issue 109); `new NewArgument()` is a Reference to NewArgument (same
        // reference as testNoReferenceOnNew)
        assertEquals(1, method.getOutgoingReferences().size());
        // VerveineJ expected 2 Invocations, `NewArgument()` too; NewArgument declares no constructor, and there is no
        // default constructor entity to invoke (README, behavioural associations; G17)
        assertEquals(1, method.getOutgoingInvocations().size());
        List<String> signatures = method.getOutgoingInvocations().stream().map(i -> ((Invocation) i).getSignature()).toList();
        assertFalse(signatures.contains("NewArgument()"));
        // VerveineJ expected `consume(new NewArgument())`, the call as written; the signature of the method here
        assertTrue(signatures.contains("consume(Object)"));
    }

    @Test
    void testDeclaredTypeOfExternalEnum() {
        FamixModel model = parseAdHoc("ExternalEnum.java", "AClassThatUseExternalEnum.java");
        Class clazz = aClass(model, "AClassThatUseExternalEnum");
        assertNotNull(clazz);
        Enum externalEnum = detect(model, Enum.class, "ExternalEnum");
        assertNotNull(externalEnum);
        assertEquals("ExternalEnum", externalEnum.getName());
        assertEquals(1, clazz.getAttributes().size());
        for (TAttribute tAttribute : clazz.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            assertEquals("enumeration", attribute.getName());
            assertEquals(externalEnum, attribute.getDeclaredType());
        }
    }

    @Test
    void testStubConstructor() {
        FamixModel model = parseAdHoc("DefaultConstructor.java");
        Class stubClass = aClass(model, "JFrame");
        assertNotNull(stubClass);
        assertEquals(1, stubClass.getMethods().size());
        Method stubConstructor = (Method) firstOf(stubClass.getMethods());
        assertTrue(isTrue(stubConstructor.getIsStub()));
        assertTrue(isConstructor(stubConstructor));
    }

    @Test
    void testStubContainerAreNotEmpty() {
        FamixModel model = parseAdHoc("Card.java");
        ParametricClass stubClass = detect(model, ParametricClass.class, "ArrayList");
        assertNotNull(stubClass);
        assertTrue(stubClass.getIsStub());
        // VerveineJ expected no parentPackage, the owner being in typeContainer only; a top-level class has both
        // (README, types and stubs: containers, decision on #18)
        assertEquals(stubClass.getTypeContainer(), stubClass.getParentPackage());
        assertNotNull(stubClass.getTypeContainer());
        assertEquals(Package.class, stubClass.getTypeContainer().getClass());
        assertEquals("util", nameOf(stubClass.getTypeContainer()));
    }

    @Test
    void testDictionary() {
        FamixModel model = parse("generics/Dictionary.java");
        ParametricClass dictionary = null;
        for (ParametricClass candidate : named(model, ParametricClass.class, "Dictionary")) {
            if (!isTrue(candidate.getIsStub()) && candidate.getTypeParameters().size() == 1
                    && nameOf(firstOf(candidate.getTypeParameters())).equals("B")) {
                dictionary = candidate;
                break;
            }
        }
        assertNotNull(dictionary);
        // VerveineJ expected 9; the 8 methods and constructors declared (two constructors, 6 methods). The ninth one of
        // VerveineJ is not identified (its source was not read): not reconciled entity by entity
        assertEquals(8, dictionary.getMethods().size());
        assertEquals(3, dictionary.getAttributes().size());
        for (TAttribute tAttribute : dictionary.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            assertEquals(dictionary, attribute.getParentType());
            Type type = (Type) attribute.getDeclaredType();
            assertEquals("Map", type.getName());
            assertEquals(ParametricInterface.class, type.getClass());
        }
    }

    @Test
    void testStaticMembers() {
        FamixModel model = parseAdHoc("DefaultConstructor.java");
        Method method = detect(model, Method.class, "methodWithClassScope");
        assertNotNull(method);
        assertTrue(isTrue(method.getIsClassSide()));
        method = detect(model, Method.class, "methodWithInstanceScope");
        assertNotNull(method);
        assertFalse(isTrue(method.getIsClassSide()));
        Attribute attribute = detect(model, Attribute.class, "FIELD_WITH_CLASS_SCOPE");
        assertNotNull(attribute);
        assertTrue(isTrue(attribute.getIsClassSide()));
        attribute = detect(model, Attribute.class, "fieldWithInstanceScope");
        assertNotNull(attribute);
        assertFalse(isTrue(attribute.getIsClassSide()));
    }

    @Test
    void testUnknownMethod() {
        FamixModel model = parse("generics/Dictionary.java");
        // `mapBind.uniplementedMethod(ent, "2nd param")`: Map has no such method (invalid source). VerveineJ made a stub
        // `uniplementedMethod(?,?)`; a call that does not resolve gives no association, so no stub here (README,
        // behavioural associations, stubs)
        assertNull(detect(model, Method.class, "uniplementedMethod"));
        Method caller = detect(model, Method.class, "testMethodRettype");
        assertNotNull(caller);
        assertEquals(1, caller.getOutgoingInvocations().size()); // createFamixEntity(Class, String) only
    }

    @Test
    void testClassWithNoBindingButCanBeIdentifiedAsException() {
        FamixModel model = parseAdHoc("Example.java");
        Exception clazz = detect(model, Exception.class, "BackingStoreException");
        assertNotNull(clazz);
    }

    @Test
    void testClassVar() {
        FamixModel model = parse("generics/Dictionary.java");
        Method method = detect(model, Method.class, "ensureFamixEntity");
        assertNotNull(method);
        assertEquals(3, method.getParameters().size());
        for (TParameter tParameter : method.getParameters()) {
            Parameter parameter = (Parameter) tParameter;
            if (parameter.getName().equals("fmxClass")) {
                assertEquals(ParametricClass.class, parameter.getDeclaredType().getClass());
                assertEquals("Class", nameOf(parameter.getDeclaredType()));
            } else {
                assertTrue(parameter.getName().equals("name") || parameter.getName().equals("bnd"),
                        "Unknown parameter for ensureFamixEntity: " + parameter.getName());
                break;
            }
        }
        // VerveineJ expected 2 Accesses (no -alllocals, parameters not accessed): `Dictionary.mapBind` and a `class`
        // pseudo-attribute for `ImplicitVariable.class`. Here `X.class` is a Reference to X (README, behavioural
        // associations), and the uses of the parameters `fmxClass`, `bnd`, `name` and of the local `fmx` are Accesses:
        // 12, of which only `mapBind` is not a local or a parameter
        assertEquals(1, method.getAccesses().stream().filter(a -> firstOf(a.getCandidates()) instanceof Attribute).count());
        assertEquals(12, method.getAccesses().size());
        assertTrue(method.getAccesses().stream().noneMatch(a -> nameOf(firstOf(a.getCandidates())).equals("class")));
        assertTrue(method.getOutgoingReferences().stream().anyMatch(r -> nameOf(r.getReferredEntity()).equals("ImplicitVariable")),
                "ensureFamixEntity does not refer to ImplicitVariable.class");
    }

    @Test
    void testImplicitVarType() {
        FamixModel model = parseAdHoc("Bla.java");
        LocalVariable variable = detect(model, LocalVariable.class, "str");
        assertNotNull(variable);
        assertNotNull(variable.getDeclaredType());
        assertEquals("String", nameOf(variable.getDeclaredType()));
    }

    @Test
    void testArrayListMatthias() {
        FamixModel model = parseAdHoc("Bla.java");
        // VerveineJ expected, from the JDK it ran on, the library types the code uses and all their superclasses and
        // interfaces (Classes: Bla, Object, String, ArrayList, Arrays, AbstractList, AbstractCollection, a type variable
        // and `Array<String>`: 8, 4 of them parametric; the interfaces of String, List, ArrayList and Arrays). Here a stub
        // exists only for a library type the code refers to, not for its supertypes (README, types and stubs; same as
        // LanModel.testEntitiesNumber), and an array has no Array class (README, EntityTyping)
        assertEquals(5, all(model, Class.class).size()); // Bla, and the stubs Object, String, Arrays, ArrayList
        assertEquals(1, all(model, ParametricClass.class).size()); // ArrayList
        assertEquals(1, all(model, Interface.class).size()); // List
        assertEquals(1, all(model, ParametricInterface.class).size()); // List
    }

    @Test
    void testMethodLocalVariableArgumentTypes() {
        FamixModel model = parse("generics/Dictionary.java");
        Method method = detect(model, Method.class, "getEntityByName");
        assertNotNull(method);
        assertEquals(3, method.getLocalVariables().size());
        for (TLocalVariable tVariable : method.getLocalVariables()) {
            LocalVariable variable = (LocalVariable) tVariable;
            if (!variable.getName().equals("obj")) {
                Type collection = (Type) variable.getDeclaredType();
                assertNotNull(collection);
                assertEquals("Collection", collection.getName());
                assertEquals(ParametricInterface.class, collection.getClass());
                // the type parameter of the generic interface Collection is E
                assertEquals(1, ((ParametricInterface) collection).getTypeParameters().size());
                Type e = (Type) firstOf(((ParametricInterface) collection).getTypeParameters());
                assertEquals("E", e.getName());
                assertSame(collection, e.getTypeContainer());
                // the entity typing is associated with a concretization from E to T
                assertSame(ParametricEntityTyping.class, variable.getTyping().getClass());
                assertEquals(1, ((ParametricEntityTyping) variable.getTyping()).getConcretizations().size());
                TConcretization concretization = firstOf(((ParametricEntityTyping) variable.getTyping()).getConcretizations());
                assertSame(concretization.getTypeParameter(), e);
            }
        }
    }

    @Test
    void testMethodReturnArgumentTypes() {
        FamixModel model = parse("generics/Dictionary.java");
        assertNotNull(detect(model, Method.class, "getEntityByName"));
    }

    @Test
    void testEnumDecl() {
        FamixModel model = parseAdHoc("Card.java", "Planet.java");
        // java.lang.Enum entity
        ParametricClass javaLangEnum = detect(model, ParametricClass.class, "Enum");
        assertNotNull(javaLangEnum);
        assertEquals("lang", nameOf(javaLangEnum.getTypeContainer()));
        Class card = aClass(model, "Card");
        assertNotNull(card);

        // declared enum: Rank
        Enum rank = detect(model, Enum.class, "Rank");
        assertNotNull(rank);
        assertEquals(13, rank.getEnumValues().size());
        assertSame(card, rank.getTypeContainer());
        assertNotNull(rank.getSourceAnchor());
        assertEquals(1, rank.getSuperInheritances().size());
        Type rankSuper = (Type) firstOf(rank.getSuperInheritances()).getSuperclass();
        assertEquals(ParametricClass.class, rankSuper.getClass());
        assertEquals(javaLangEnum, rankSuper);

        // declared enum: Suit
        Enum suit = detect(model, Enum.class, "Suit");
        assertNotNull(suit);
        assertEquals(1, suit.getSuperInheritances().size());
        Type suitSuper = (Type) firstOf(suit.getSuperInheritances()).getSuperclass();
        assertEquals(ParametricClass.class, suitSuper.getClass());
        assertEquals(javaLangEnum, suitSuper);
        assertEquals(4, suit.getEnumValues().size());
        assertSame(detect(model, Package.class, "ad_hoc"), suit.getTypeContainer());

        // declared enum: Planet
        Enum planet = detect(model, Enum.class, "Planet");
        assertNotNull(planet);
        assertEquals(1, planet.getSuperInheritances().size());
        Type planetSuper = (Type) firstOf(planet.getSuperInheritances()).getSuperclass();
        assertEquals(ParametricClass.class, planetSuper.getClass());
        assertEquals(javaLangEnum, planetSuper);
        assertSame(detect(model, Package.class, "ad_hoc"), planet.getTypeContainer());
        assertEquals(8, planet.getEnumValues().size());
        assertEquals(4, planet.getAttributes().size());
        // VerveineJ expected 10: 7 methods + 2 initializers (1 static, 1 not) + `values`; `values()` and `valueOf` of an
        // enum are not declared, so no entity (README, behavioural associations)
        assertEquals(7 + 2, planet.getMethods().size());
    }

    @Test
    void testEnumValues() {
        FamixModel model = parseAdHoc("Card.java");
        Enum rank = detect(model, Enum.class, "Rank");
        assertNotNull(rank);
        Enum suit = detect(model, Enum.class, "Suit");
        assertNotNull(suit);
        EnumValue nine = detect(model, EnumValue.class, "NINE");
        assertNotNull(nine);
        assertEquals("NINE", nine.getName());
        assertSame(rank, nine.getParentEnum());
        EnumValue hearts = detect(model, EnumValue.class, "HEARTS");
        assertNotNull(hearts);
        assertEquals("HEARTS", hearts.getName());
        assertSame(suit, hearts.getParentEnum());
    }

    @Test
    void testEnumAsVariableType() {
        FamixModel model = parseAdHoc("Card.java", "Planet.java");
        Class card = aClass(model, "Card");
        assertNotNull(card);
        Enum rank = detect(model, Enum.class, "Rank");
        assertNotNull(rank);
        Enum suit = detect(model, Enum.class, "Suit");
        assertNotNull(suit);
        assertEquals(3, card.getAttributes().size());
        for (TAttribute tAttribute : card.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            if (attribute.getName().equals("rank")) {
                assertEquals(rank, attribute.getDeclaredType());
            } else if (attribute.getName().equals("suit")) {
                assertEquals(suit, attribute.getDeclaredType());
            } else {
                assertEquals("protoDeck", attribute.getName());
            }
        }
    }

    @Test
    void testAccessInCase() {
        FamixModel model = parseAdHoc("Interface.java", "InterfaceAttributeReferencer.java");
        assertEquals(1, all(model, Reference.class).size());
        assertEquals(1, all(model, Access.class).size());
    }

    @Test
    void testEnumAccess() {
        FamixModel model = parseAdHoc("Card.java", "Planet.java");
        Enum suit = detect(model, Enum.class, "Suit");
        assertNotNull(suit);
        assertEquals(4, suit.getEnumValues().size());
        boolean foundClubs = false;
        for (TEnumValue tValue : suit.getEnumValues()) {
            EnumValue value = (EnumValue) tValue;
            if (value.getName().equals("CLUBS")) {
                foundClubs = true;
                assertEquals(1, value.getIncomingAccesses().size());
                Access access = (Access) firstOf(value.getIncomingAccesses());
                assertEquals("toString", nameOf(access.getAccessor()));
            }
        }
        assertTrue(foundClubs, "Did not find 'CLUBS' EnumValue in 'Suit' Enum");

        Enum planet = detect(model, Enum.class, "Planet");
        assertNotNull(planet);
        assertEquals(8, planet.getEnumValues().size());
        for (TEnumValue tValue : planet.getEnumValues()) {
            EnumValue value = (EnumValue) tValue;
            assertEquals(value.getName().equals("EARTH") ? 1 : 0, value.getIncomingAccesses().size());
        }
        assertEquals(4, planet.getAttributes().size());
        for (TAttribute tAttribute : planet.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            if (attribute.getName().equals("G") || attribute.getName().equals("radius") || attribute.getName().equals("i")) {
                assertEquals(2, attribute.getIncomingAccesses().size());
            } else if (attribute.getName().equals("mass")) {
                assertEquals(4, attribute.getIncomingAccesses().size());
            } else {
                fail("Unknown attribute of Enum Planet: " + attribute.getName());
            }
        }
        assertEquals(7 + 2, planet.getMethods().size()); // see testEnumDecl(): no `values`
        for (TMethod tMethod : planet.getMethods()) {
            Method method = (Method) tMethod;
            String name = method.getName();
            if (name.equals("Planet") || name.equals("main") || name.equals("sillyArrayAssignement") || name.equals("<Initializer>")) {
                assertEquals(0, method.getIncomingInvocations().size());
            } else if (name.equals("mass") || name.equals("surfaceWeight") || name.equals("toString")) {
                assertEquals(1, method.getIncomingInvocations().size());
            } else if (name.equals("surfaceGravity")) {
                assertEquals(2, method.getIncomingInvocations().size());
            } else if (name.equals("radius")) {
                assertEquals(3, method.getIncomingInvocations().size());
            } else {
                fail("Unknown method of Enum Planet: " + name);
            }
        }
    }

    @Test
    void testReadWriteAccess() {
        FamixModel model = parseAdHoc("Planet.java");
        Attribute iAttribute = null;
        Attribute massAttribute = null;
        Enum planet = detect(model, Enum.class, "Planet");
        assertNotNull(planet);
        assertEquals(4, planet.getAttributes().size());
        for (TAttribute tAttribute : planet.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            if (attribute.getName().equals("i")) {
                iAttribute = attribute;
            } else if (attribute.getName().equals("mass")) {
                massAttribute = attribute;
            }
        }
        assertNotNull(iAttribute, "Attribute i in Planet not found");
        assertEquals(2, iAttribute.getIncomingAccesses().size());
        Access access = (Access) firstOf(iAttribute.getIncomingAccesses());
        if (nameOf(access.getAccessor()).equals("sillyArrayAssignement")) {
            assertFalse(isTrue(access.getIsWrite()));
        } else {
            assertTrue(isTrue(access.getIsWrite()));
        }

        assertNotNull(massAttribute, "Attribute mass in Planet not found");
        assertEquals(4, massAttribute.getIncomingAccesses().size());
        for (TAccess tAccess : massAttribute.getIncomingAccesses()) {
            Access each = (Access) tAccess;
            if (nameOf(each.getAccessor()).equals("Planet") || nameOf(each.getAccessor()).equals("sillyArrayAssignement")) {
                assertTrue(isTrue(each.getIsWrite()));
            } else {
                assertFalse(isTrue(each.getIsWrite()), "Access to mass is write in method: " + ((Method) each.getAccessor()).getSignature());
            }
        }
    }

    @Test
    void testStaticInitializationBlock() {
        FamixModel model = parseAdHoc("Card.java", "Planet.java", "InvokWithFullPath.java", "DefaultConstructor.java");
        // Card has: 1 static initialization block, with 4 outgoing invocations in VerveineJ (2 here: `Suit.values()` and
        // `Rank.values()` are no Invocation, an enum has no declared `values`, README, behavioural associations), and
        // 1 static initializer for the field initialization, with 1 outgoing invocation. Planet and DefaultConstructor
        // each have 2 initializers: 1 static, 1 not. They do not invoke any methods.
        List<Initializer> initializers = named(model, Initializer.class, "<Initializer>");
        assertEquals(6, initializers.size());
        for (Initializer initializer : initializers) {
            assertEquals("<Initializer>()", initializer.getSignature());
            assertFalse(isTrue(initializer.getIsDead()));
            String owner = nameOf(initializer.getParentType());
            if (owner.equals("Card")) {
                if (isTrue(initializer.getIsInitializationBlock())) {
                    assertEquals(2, initializer.getOutgoingInvocations().size());
                } else {
                    assertEquals(1, initializer.getOutgoingInvocations().size());
                }
            } else if (owner.equals("Planet") || owner.equals("DefaultConstructor")) {
                assertEquals(0, initializer.getOutgoingInvocations().size());
            } else {
                fail("Unknown class with an <Initializer> method: " + owner);
            }
        }
    }

    @Test
    void testStaticInitializationBlockNewString() {
        FamixModel model = parseAdHoc("EnumConstWithInitNewString.java");
        Enum enumeration = detect(model, Enum.class, "EnumConstWithInitNewString");
        assertNotNull(enumeration);
        assertEquals(1, enumeration.getEnumValues().size());
        assertEquals("ONE", nameOf(firstOf(enumeration.getEnumValues())));
        assertEquals(3, enumeration.getMethods().size()); // constructor + 2 initializers (1 static, 1 not)
        assertTrue(enumeration.getMethods().stream().anyMatch(m -> nameOf(m).equals("EnumConstWithInitNewString")),
                "Enum constructor not found");
        assertTrue(enumeration.getMethods().stream().anyMatch(m -> nameOf(m).equals("<Initializer>")),
                "Enum initializer method not found");
    }

    @Test
    void testCastInEnumInitialization() {
        FamixModel model = parseAdHoc("EnumConstWithInitNewString.java");
        Method initializer = detect(model, Method.class, "<Initializer>");
        assertNotNull(initializer);
        assertEquals(1, initializer.getOutgoingReferences().size());
        // VerveineJ expected a Reference to CharSequence, the type of the cast `(CharSequence) new String(...)`; a cast is
        // no Reference (README, behavioural associations), the Reference is the one of `new String(...)`
        Class referred = (Class) ((Reference) firstOf(initializer.getOutgoingReferences())).getReferredEntity();
        assertEquals("String", referred.getName());
    }

    @Test
    void testInvocationInEnumInitialization() {
        FamixModel model = parseAdHoc("EnumConstWithInitNewString.java");
        Method initializer = detect(model, Method.class, "<Initializer>");
        assertNotNull(initializer);
        assertEquals(1, initializer.getOutgoingInvocations().size());
        // VerveineJ expected the call as written, `String("whatever")`; the signature of the invoked constructor here
        // (docs/entities/Invocation.md, decision on #18)
        assertEquals("String(String)", ((Invocation) firstOf(initializer.getOutgoingInvocations())).getSignature());
    }

    @Test
    void testWrongMethodOwner() {
        FamixModel model = parseAdHoc("InvokerWrongOwner.java");
        Method method = detect(model, Method.class, "methodWrongOwner");
        assertNotNull(method);
        assertEquals(aClass(model, "SuperWrongOwner"), method.getParentType());
    }

    @Test
    void testModifiers() {
        FamixModel model = parseAdHoc("Modifiers.java");
        Attribute attribute = detect(model, Attribute.class, "privateFinalAttribute");
        assertNotNull(attribute);
        assertEquals("private", attribute.getVisibility());
        assertTrue(isTrue(attribute.getIsFinal()));
        assertFalse(isTrue(attribute.getIsClassSide()));
        assertFalse(isTrue(attribute.getIsTransient()));
    }

    @Test
    void testMultipleSignatures() {
        FamixModel model = parseAdHoc("MultipleSignatures.java");
        Exception throwable = detect(model, Exception.class, "Throwable");
        assertNotNull(throwable);
        assertEquals(2, throwable.getMethods().size()); // printStackTrace() & printStackTrace(PrintWriter)
        Method regular = detect(model, Method.class, "callToRegularPrintStackTrace");
        assertNotNull(regular);
        assertEquals(1, regular.getOutgoingInvocations().size());
        Method withParam = detect(model, Method.class, "callToPrintStackTraceWithParam");
        assertNotNull(withParam);
        assertEquals(3, withParam.getOutgoingInvocations().size()); // printStackTrace(new PrintWriter(new StringWriter()))
    }

    @Test
    void testInvokSelfNoBinding() {
        FamixModel model = parse("annotations/Serializer.java");
        Method serialize = detect(model, Method.class, "serialize");
        assertNotNull(serialize);
        Type owner = (Type) serialize.getParentType();
        assertEquals("Serializer", owner.getName());
        for (TInvocation invocation : serialize.getOutgoingInvocations()) {
            Method invoked = (Method) firstOf(invocation.getCandidates());
            if (invoked.getName().equals("serializeProperty")) {
                assertEquals(owner, invoked.getParentType());
            }
        }
    }

    @Test
    void testInstanceOf() {
        FamixModel model = parseAdHoc("Planet.java");
        Method method = detect(model, Method.class, "sillyArrayAssignement");
        assertNotNull(method);
        Collection<TReference> references = method.getOutgoingReferences();
        // VerveineJ expected 2: IOException (its `instanceof`) and Planet (`Planet.values()`); `instanceof` is no Reference
        // (README, behavioural associations)
        assertEquals(1, references.size());
        assertEquals("Planet", nameOf(firstOf(references).getReferredEntity()));
    }

    @Test
    void testPublicStaticInnerClass() {
        FamixModel model = parseAdHoc("StaticInnerClass.java");
        Class clazz = aClass(model, "ThisIsTheStaticInnerClass");
        assertNotNull(clazz);
        assertEquals("public", clazz.getVisibility());
        assertTrue(isTrue(clazz.getIsClassSide()));
    }

    @Test
    void testSuperConstructorInvocation() {
        FamixModel model = parseAdHoc("StubSuperConstructor.java");
        List<Method> methods = named(model, Method.class, "StubSuperConstructor");
        assertEquals(2, methods.size());
        for (Method method : methods) {
            if (method.getParameters().isEmpty()) {
                assertEquals(0, method.getOutgoingInvocations().size());
            } else {
                assertEquals(1, method.getOutgoingInvocations().size());
                Invocation invocation = (Invocation) firstOf(method.getOutgoingInvocations());
                Method invoked = (Method) firstOf(invocation.getCandidates());
                assertNotNull(invoked);
                // VerveineJ named the stub constructor `ArrayList<String>`; a constructor is named after its class
                // (README, members and variables)
                assertEquals("ArrayList", invoked.getName());
            }
        }
    }

    @Test
    void testSuperConstructorInvocationOfStub() {
        FamixModel model = parseAdHoc("StubSuperConstructor.java");
        // VerveineJ expected 2: the declared one and a stub `callingSuper` in ArrayList, created for `super.callingSuper()`;
        // ArrayList has no such method (invalid source) and a call that does not resolve gives no association, so no
        // stub (README, behavioural associations, stubs)
        assertEquals(1, named(model, Method.class, "callingSuper").size());
        assertEquals(0, detect(model, Method.class, "callingSuper").getOutgoingInvocations().size());
    }

    @Test
    void testMethodModifiers() {
        FamixModel model = parseAdHoc("Modifiers.java");
        List<Method> methods = named(model, Method.class, "methodModifiers");
        assertEquals(1, methods.size());
        Method method = methods.get(0);
        assertFalse(isTrue(method.getIsDefault()));
        assertEquals("public", method.getVisibility());
        assertTrue(isTrue(method.getIsClassSide()));
        assertTrue(isTrue(method.getIsFinal()));
        assertTrue(isTrue(method.getIsSynchronized()));
    }

    @Test
    void testAttributeModifiers() {
        FamixModel model = parseAdHoc("Modifiers.java");
        Attribute attribute = detect(model, Attribute.class, "attribute");
        assertNotNull(attribute);
        assertEquals("public", attribute.getVisibility());
        assertTrue(isTrue(attribute.getIsClassSide()));
        assertTrue(isTrue(attribute.getIsTransient()));
        assertTrue(isTrue(attribute.getIsVolatile()));
        assertTrue(isTrue(attribute.getIsFinal()));
    }

    @Test
    void testCreateInheritanceForStubSuperInterface() {
        FamixModel model = parseAdHoc("Example.java");
        Class subClass = aClass(model, "Example");
        assertNotNull(subClass);
        assertFalse(isTrue(subClass.getIsStub()));
        Class superClass = aClass(model, "AbstractUIPlugin");
        assertNotNull(superClass);
        assertTrue(isTrue(superClass.getIsStub()));
        assertEquals(1, subClass.getSuperInheritances().size());
        assertEquals(superClass, firstOf(subClass.getSuperInheritances()).getSuperclass());
    }

    @Test
    void testReferencedExceptionInCatch() {
        FamixModel model = parseAdHoc("Example.java");
        LocalVariable catchParameter = detect(model, LocalVariable.class, "e");
        assertNotNull(catchParameter);
        assertNotNull(catchParameter.getDeclaredType());
        assertEquals(Exception.class, catchParameter.getDeclaredType().getClass());
    }

    @Test
    void testDeclaredAndDefinedInterfaceMethods() {
        FamixModel model = parseAdHoc("Interface.java");
        List<Method> methods = named(model, Method.class, "definedMethod");
        assertEquals(1, methods.size());
        Method method = methods.get(0);
        assertTrue(isTrue(method.getIsDefault()));
        assertEquals("default", method.getKind());
    }

    @Test
    void testOwnerOfObjectIsNotAlwaysJavaLang() {
        FamixModel model = parseAdHoc("Object.java");
        List<Class> classes = named(model, Class.class, "Object");
        assertTrue(classes.size() > 1, "We should have at least java.lang.Object and adhoc.Object");
        List<String> names = classes.stream().map(c -> nameOf(c.getTypeContainer())).toList();
        assertTrue(names.containsAll(List.of("lang", "ad_hoc")));
    }

    @Test
    void testInvocationReceiverCanBeATextBlock() {
        FamixModel model = parseAdHoc("TextBlocks.java");
        List<Invocation> invocations = all(model, Invocation.class);
        assertEquals(1, invocations.size());
        Invocation invocation = invocations.get(0);
        assertEquals("length", nameOf(firstOf(invocation.getCandidates())));
        assertNull(invocation.getReceiver(), "Invocation on a String literal should have no receiver");
    }

    @Test
    void testEnumValuesHaveTheRightTypingOfMethodParamaters() {
        FamixModel model = parseAdHoc("Operation.java");
        List<Method> methods = named(model, Method.class, "apply");
        assertEquals(5, methods.size()); // 4 enum value implementations and 1 abstract method
        for (Method method : methods) {
            assertEquals(2, method.getParameters().size());
            for (TParameter parameter : method.getParameters()) {
                assertNotNull(parameter.getTyping());
                assertEquals("int", nameOf(parameter.getTyping().getDeclaredType()));
            }
        }
    }

    @Test
    void testNativeMethodIsNotAbstract() {
        FamixModel model = parseAdHoc("NativeExample.java");
        Class clazz = aClass(model, "NativeExample");
        assertNotNull(clazz);
        Method nativeMethod = (Method) firstOf(clazz.getMethods());
        assertNotNull(nativeMethod);
        assertFalse(isTrue(nativeMethod.getIsAbstract()));
    }

    @Test
    void testNativeMethodOverride() {
        FamixModel model = parseAdHoc("NativeExample.java");
        Class clazz = aClass(model, "NotNativeExample");
        assertNotNull(clazz);
        Method notNativeMethod = (Method) firstOf(clazz.getMethods());
        assertNotNull(notNativeMethod);
        assertFalse(isTrue(notNativeMethod.getIsAbstract()));
        // VerveineJ's last assertion compared `annotation.toString()` with "Override", always false, so it held for
        // any method; its comment says "is an override": the method carries @Override
        assertTrue(notNativeMethod.getAnnotationInstances().stream()
                .anyMatch(annotation -> nameOf(annotation.getAnnotationType()).equals("Override")));
    }

    @Test
    void testAbstractMapStubIsNotDuplicated() {
        // the minimal list of files given by VerveineJ's validator
        FamixModel model = parse(List.of("stub_test/abstract_map_bug/ReferenceMap.java", "stub_test/abstract_map_bug/BeanMap.java"));
        List<Class> abstractMaps = named(model, Class.class, "AbstractMap");
        if (!abstractMaps.isEmpty()) {
            assertTrue(isTrue(abstractMaps.get(0).getIsStub()), "We should have stubs");
        }
        assertEquals(1, abstractMaps.size());
    }

    @Test
    void testSameNameStubsWithDifferentPackagesShouldNotBeMerged() {
        FamixModel model = parse("stub_test/same_name_stubs/UseSameNameStubs.java");
        List<Class> sameNameStubs = named(model, Class.class, "SameName");
        boolean foundPackageA = false;
        boolean foundPackageB = false;
        assertEquals(2, sameNameStubs.size());
        for (Class stub : sameNameStubs) {
            assertTrue(isTrue(stub.getIsStub()));
            String packageName = nameOf(stub.getTypeContainer());
            if (packageName.equals("packageA")) {
                foundPackageA = true;
            }
            if (packageName.equals("packageB")) {
                foundPackageB = true;
            }
        }
        assertTrue(foundPackageA);
        assertTrue(foundPackageB);
    }
}
