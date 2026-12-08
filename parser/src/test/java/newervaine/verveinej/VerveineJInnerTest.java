package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixtraits.*;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Comparator;
import java.util.List;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Inner (#64), on resources/inner.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJInnerTest {

    @Test
    void testNumberOfClass() {
        FamixModel model = parse("inner");
        List<Class> classes = all(model, Class.class);
        // VerveineJ expected 10 classes, 4 interfaces, 6 stubs and 4 declared classes: it modelled the supertypes of
        // the stub Long (Serializable, Comparable, Constable, ConstantDesc: stubs are only made for the library types
        // the code refers to, README, types and stubs) and the local class AClass, which is in the body of
        // `private myMethod()`, an invalid method with no return type (skipped, new README choice)
        assertEquals(8, classes.size());
        assertEquals(0, all(model, Interface.class).size());
        // the stubs: Object, Long, Canard, Patate, Click
        assertEquals(5, classes.stream().filter(c -> isTrue(c.getIsStub())).count());
        // InnerClass, _Anonymous(Patate), _Anonymous(Canard)
        assertEquals(3, classes.stream().filter(c -> !isTrue(c.getIsStub())).count());
        assertEquals(2, classes.stream().filter(c -> !isTrue(c.getIsStub()) && c.getName().contains("Anonymous")).count());
    }

    @Test
    void testAnonymousClassArePatateAndCanard() {
        FamixModel model = parse("inner");
        List<Class> classes = all(model, Class.class).stream()
                .filter(c -> !isTrue(c.getIsStub()) && c.getName().contains("Anonymous"))
                .sorted(Comparator.comparing(Class::getName)).toList();
        assertEquals("_Anonymous(Canard)", classes.get(0).getName());
        assertEquals("_Anonymous(Patate)", classes.get(1).getName());
    }

    @Test
    void testInvocationsOfPatateAndCanardConstructor() {
        FamixModel model = parse("inner");
        List<Invocation> invocations = all(model, Invocation.class).stream()
                .sorted(Comparator.comparing(Invocation::getSignature)).toList();
        // VerveineJ expected 4 invocations, with signatures like `_Anonymous(Canard)(new Patate()...`; the signature
        // here is the one of the invoked constructor (docs/entities/Invocation.md, decision on #18), and an anonymous
        // class has no constructor of its own to invoke (README, behavioural associations)
        assertEquals(2, invocations.size());
        assertEquals("Canard()", invocations.get(0).getSignature());
        assertEquals("Patate()", invocations.get(1).getSignature());
    }

    @Test
    void testMyMethodHasLocalVariableTest() {
        FamixModel model = parse("inner");
        // VerveineJ expected the method myMethod with its local variable `test`; `private myMethod()` has no return
        // type and is not a constructor (invalid source): it is reported on stderr and skipped with its body
        // (new README choice)
        assertEquals(0, named(model, Method.class, "myMethod").size());
        assertEquals(0, named(model, LocalVariable.class, "test").size());
    }
}
