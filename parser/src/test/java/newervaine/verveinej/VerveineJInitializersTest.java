package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Initializers (#64), on resources/initializers. VerveineJ
 * models the constructors as Initializers and builds the default constructors; here a constructor is a Method,
 * a class with no constructor has none (Method.md, decision on #18) and each initialization block is an Initializer.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJInitializersTest {

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

    @Test
    void testNumberOfMethods() {
        FamixModel model = parse("initializers");

        // VerveineJ expected 28. Here 27: 16 declared methods and constructors (ClassWithInitializers 3 constructors and
        // 7 methods, SuperclassWithConstructor 1 and 1, MyClass 2 constructors, aMethod, main), the 10 Initializers of
        // testNumberOfInitializers, and the stub constructor HashSet() of `new HashSet<>()`. VerveineJ also builds the
        // default constructors (Method.md, decision on #18: none here) and merges the initialization blocks of a class;
        // the difference is not reconciled entity by entity (VerveineJ's list was not read)
        assertEquals(27, all(model, Method.class).size());
    }

    @Test
    void testNumberOfInitializers() {
        FamixModel model = parse("initializers");

        // VerveineJ expected 17, 8 of them constructors (testConstructors). Here ClassWithInitializers has the 2
        // `<Initializer>` of its field initializers (static, instance), 2 static blocks and 2 instance blocks (README,
        // members and variables: each block is its own Initializer); SuperclassWithConstructor, ClassWithInnerClass,
        // the anonymous class of `ic` and MyClassUserInInitializer have the `<Initializer>` of their field initializer
        assertEquals(10, all(model, Initializer.class).size());
    }

    @Test
    void testImplicitGenericInitializer() {
        FamixModel model = parse("initializers/ImplicitGenericConstructor.java");

        // VerveineJ expected 1: the default constructor of ImplicitGenericConstructor, which is an Initializer there;
        // no default constructor here (Method.md, decision on #18) and nothing else to initialize
        assertEquals(0, all(model, Initializer.class).size());
        assertEquals(0, all(model, Method.class).stream().filter(m -> isConstructor(m) && !isTrue(m.getIsStub())).count());
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's EntityDictionary.ensureFamixInitializer")
    void testCreatedInitializerIsInRepository() {
    }

    @Test
    void testConstructors() {
        FamixModel model = parse("initializers");

        List<Method> constructors = all(model, Method.class).stream()
                .filter(m -> isConstructor(m) && !isTrue(m.getIsStub())).toList();

        // VerveineJ expected 8, as Initializers; its own list in the test: the default constructors of
        // SuperclassWithImplicitConstructor, of InnerClass and of Object, one of MyClass, SuperclassWithConstructor 1 and
        // ClassWithInitializers 3. Here the declared constructors only (Method.md, decision on #18: no default
        // constructor, a constructor is a Method): SuperclassWithConstructor 1, ClassWithInitializers 3, MyClass 2.
        // The two lists are not reconciled entity by entity (MyClass has two constructors here, one in VerveineJ's list)
        assertEquals(6, constructors.size());

        for (Method constructor : constructors) {
            assertEquals(((Type) constructor.getParentType()).getName(), constructor.getName());
        }
    }

    @Test
    void testInstanceInitializationBlocks() {
        FamixModel model = parse("initializers");

        Predicate<Initializer> isInstanceInitializationBlock =
                initializer -> isTrue(initializer.getIsInitializationBlock()) && !isTrue(initializer.getIsClassSide());
        List<Initializer> instanceBlocks = all(model, Initializer.class).stream().filter(isInstanceInitializationBlock).toList();

        // VerveineJ expected 1 (it merges the blocks of a class); each block is an Initializer here (README, members
        // and variables), and ClassWithInitializers has two
        assertEquals(2, instanceBlocks.size());
        for (Initializer block : instanceBlocks) {
            assertEquals("ClassWithInitializers", ((Class) block.getParentType()).getName());
        }
    }

    @Test
    void testStaticInitializationBlock() {
        FamixModel model = parse("initializers");

        Predicate<Initializer> isStaticInitializationBlock =
                initializer -> isTrue(initializer.getIsInitializationBlock()) && isTrue(initializer.getIsClassSide());
        List<Initializer> staticBlocks = all(model, Initializer.class).stream().filter(isStaticInitializationBlock).toList();

        // VerveineJ expected 1: same difference as for the instance blocks
        assertEquals(2, staticBlocks.size());
        for (Initializer block : staticBlocks) {
            assertEquals("ClassWithInitializers", ((Class) block.getParentType()).getName());
        }
    }

    @Test
    void testClassWithInnerClass() {
        FamixModel model = parse("initializers");

        Class classWithInnerClass = detect(model, Class.class, "ClassWithInnerClass");
        assertNotNull(classWithInnerClass);

        // the `<Initializer>` of `ic`; VerveineJ's default constructor is not built (Method.md, decision on #18)
        assertEquals(1, classWithInnerClass.getMethods().size());

        TMethod initializer = firstOf(classWithInnerClass.getMethods());
        assertNotNull(initializer);
        assertEquals(Initializer.class, initializer.getClass());

        assertEquals(1, initializer.getAccesses().size());
        TAccessible foundAttribute = firstOf(firstOf(initializer.getAccesses()).getCandidates());

        assertEquals(firstOf(classWithInnerClass.getAttributes()), foundAttribute);
        assertEquals(firstOf(classWithInnerClass.getTypes()), ((Attribute) foundAttribute).getDeclaredType());
    }

    @Test
    void testInnerClass() {
        FamixModel model = parse("initializers");

        Class innerClass = detect(model, Class.class, "_Anonymous(InnerClass)");
        assertNotNull(innerClass);

        // VerveineJ expected 2, a constructor and the `<Initializer>`: no default constructor here (Method.md,
        // decision on #18)
        assertEquals(1, innerClass.getMethods().size());

        TMethod initializer = firstOf(innerClass.getMethods());
        assertEquals(Initializer.class, initializer.getClass());

        assertEquals(1, initializer.getAccesses().size());
        TAccessible foundAttribute = firstOf(firstOf(initializer.getAccesses()).getCandidates());
        assertEquals(firstOf(innerClass.getAttributes()), foundAttribute);
    }

    @Test
    void testInitializerOfClassUsedInStaticInitializer() {
        FamixModel model = parse(List.of("initializers/MyClassUserInInitializer.java", "initializers/MyClass.java"));

        Method constructor = (Method) firstOf(detect(model, Class.class, "MyClass").getMethods());
        // VerveineJ expected the constructor typed by `void`; a constructor has no typing (Method.md, decision on #18)
        assertTrue(isConstructor(constructor));
        assertNull(constructor.getTyping());
    }

    @Test
    void testNotConfusingConstructorsWhenParsingInitializerFirst() {
        FamixModel model = parse(List.of("initializers/MyClassUserInInitializer.java",
                "initializers/MyClassUser.java", "initializers/MyClass.java"));

        assertEachConstructorOfMyClassIsInvokedOnce(model);
    }

    @Test
    void testNotConfusingConstructorsWhenParsingInitializerSecond() {
        FamixModel model = parse(List.of("initializers/MyClassUser.java",
                "initializers/MyClassUserInInitializer.java", "initializers/MyClass.java"));

        assertEachConstructorOfMyClassIsInvokedOnce(model);
    }

    private void assertEachConstructorOfMyClassIsInvokedOnce(FamixModel model) {
        Collection<TMethod> methods = detect(model, Class.class, "MyClass").getMethods();

        Method firstConstructor = (Method) methods.stream().filter(m -> ((Method) m).getParameters().isEmpty()).findFirst().get();
        Method secondConstructor = (Method) methods.stream().filter(m -> ((Method) m).getParameters().size() == 1).findFirst().get();

        assertEquals(1, firstConstructor.getIncomingInvocations().size());
        assertEquals(1, secondConstructor.getIncomingInvocations().size());
    }
}
