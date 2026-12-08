package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.*;

import java.util.ArrayList;
import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_EntityTyping (#64), on resources/entity_typing. They are
 * regression tests of VerveineJ against duplicated EntityTypings of void methods and unified methods.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJEntityTypingTest {

    @Test
    void testEntityTypingForVoidMethodsAreCorrectlyLinked() {
        FamixModel model = parse("entity_typing/VoidTyping.java");

        int totalVoidTyping = 0;
        List<String> typedMethodName = new ArrayList<>();

        for (EntityTyping typing : all(model, EntityTyping.class)) {
            if ("void".equals(typing.getDeclaredType().getName())) {
                if (typing.getTypedEntity() instanceof Method method) {
                    typedMethodName.add(method.getName());
                    totalVoidTyping++;
                }
            }
        }

        assertTrue(typedMethodName.contains("myVoidMethod"));
        assertTrue(typedMethodName.contains("myVoidMethod2"));
        assertTrue(typedMethodName.contains("myVoidMethod3"));

        // 3 methods, 3 typing + regression test
        assertEquals(3, totalVoidTyping);
        assertEquals(3, all(model, EntityTyping.class).size());
    }

    @Test
    void testEntityTypingForNonVoidMethodsAreCorrectlyLinked() {
        FamixModel model = parse("entity_typing/MethodTyping.java");

        int totalStringTyping = 0;
        int totalIntTyping = 0;
        List<String> typedMethodName = new ArrayList<>();

        for (EntityTyping typing : all(model, EntityTyping.class)) {
            if (typing.getTypedEntity() instanceof Method method) {
                String typeName = typing.getDeclaredType().getName();
                if ("String".equals(typeName)) {
                    totalStringTyping++;
                    typedMethodName.add(method.getName());
                } else if ("int".equals(typeName)) {
                    totalIntTyping++;
                    typedMethodName.add(method.getName());
                }
            }
        }

        assertTrue(typedMethodName.contains("myStringMethod"));
        assertTrue(typedMethodName.contains("myIntMethod"));

        assertEquals(1, totalIntTyping);
        assertEquals(1, totalStringTyping);

        // VerveineJ expected 4, "4 methods in total": the constructor is typed `void` there. Here 3 typings, the
        // methods myVoidMethod, myStringMethod and myIntMethod; a constructor has no typing (Method.md, decision on #18)
        assertEquals(3, all(model, EntityTyping.class).size());
    }

    @Test
    void testConstructorsDoNotHaveDeclaredType() {
        FamixModel model = parse("entity_typing/MethodTyping.java");

        int constructorCount = 0;

        for (Method method : all(model, Method.class)) {
            if (isConstructor(method)) {
                constructorCount++;
                // VerveineJ expected a declared type named `void`: a constructor has no typing (Method.md, decision on #18)
                assertNull(method.getTyping());
                assertNull(method.getDeclaredType());
            }
        }
        assertTrue(constructorCount >= 1);
    }

    @Test
    void testArrayListConstructorEntityTypingShouldNotBeDupplicatedWithVoid() {
        FamixModel model = parse(List.of("entity_typing/ArrayListInstantiator.java", "entity_typing/ArrayListExtender.java"));

        List<Method> targetMethods = new ArrayList<>();
        for (Method method : all(model, Method.class)) {
            if ("ArrayList".equals(method.getName()) && "ArrayList()".equals(method.getSignature())) {
                targetMethods.add(method);
            }
        }

        int voidCount = 0;
        for (EntityTyping typing : all(model, EntityTyping.class)) {
            if ("void".equals(typing.getDeclaredType().getName()) && targetMethods.contains(typing.getTypedEntity())) {
                voidCount++;
            }
        }

        // `new ArrayList()` and `super()` share one stub constructor, and VerveineJ expected 1 void typing on it
        // (not duplicated): a constructor has no typing (Method.md, decision on #18)
        assertEquals(1, targetMethods.size());
        assertEquals(0, voidCount);
    }

    @Test
    void testNoUnificationForSameNameInDifferentPackages() {
        FamixModel model = parse(List.of("entity_typing/packageA/SameName.java", "entity_typing/packageB/SameName.java"));

        List<Class> targetClasses = named(model, Class.class, "SameName");
        List<Method> targetMethods = all(model, Method.class).stream()
                .filter(m -> "doSomething".equals(m.getName()) && "doSomething()".equals(m.getSignature())).toList();

        // exactly 2 classes and 2 methods, not unified into one
        assertEquals(2, targetClasses.size());
        assertEquals(2, targetMethods.size());

        Class class1 = targetClasses.get(0);
        Class class2 = targetClasses.get(1);

        assertNotNull(class1.getTypeContainer());
        assertNotNull(class2.getTypeContainer());
        assertNotEquals(class1.getTypeContainer(), class2.getTypeContainer());
    }

    @Test
    void testOveloadedMethodsAreNotUnified() {
        FamixModel model = parse("entity_typing/OverloadedMethods.java");

        // 3 methods (not an unification case)
        assertEquals(3, named(model, Method.class, "doSomething").size());
    }

    @Test
    void testOverriddenMethodsAreNotUnified() {
        FamixModel model = parse(List.of("entity_typing/OverloadedMethods.java", "entity_typing/OverridingMethods.java"));

        List<Method> targetMethods = all(model, Method.class).stream()
                .filter(m -> "doSomething".equals(m.getName()) && "doSomething()".equals(m.getSignature())).toList();

        // 2 doSomething without parameters, in the class and in the superclass
        assertEquals(2, targetMethods.size());

        Method method1 = targetMethods.get(0);
        Method method2 = targetMethods.get(1);

        assertNotNull(method1.getParentType());
        assertNotNull(method2.getParentType());
        assertNotEquals(method1.getParentType(), method2.getParentType());
    }
}
