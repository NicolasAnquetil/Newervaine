package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Lambdas (#64), on resources/lambdas. VerveineJ's
 * {@code -alllocals} option (also the local variables of lambdas) is always on here: the lambda parameters are
 * LocalVariables (README, members and variables).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJLambdasTest {

    private final FamixModel model = parse("lambdas");

    @Test
    void testLambdaTypedParameter() {
        Method meth = detect(model, Method.class, "<Initializer>");
        assertNotNull(meth);

        LocalVariable seg1 = null;
        LocalVariable seg2 = null;
        assertEquals(2, meth.getLocalVariables().size());
        for (TLocalVariable tlvar : meth.getLocalVariables()) {
            LocalVariable lvar = (LocalVariable) tlvar;
            if (lvar.getName().equals("seg1")) {
                seg1 = lvar;
            } else if (lvar.getName().equals("seg2")) {
                seg2 = lvar;
            } else {
                fail("Unknown local variable:" + lvar.getName());
            }
        }
        assertNotNull(seg1);
        assertNotNull(seg2);
    }

    @Test
    void testLambdaUnTypedParameter() {
        Method meth = detect(model, Method.class, "WithLambda");
        assertNotNull(meth);

        LocalVariable col = null;
        LocalVariable found = null;
        LocalVariable t = null;
        assertEquals(3, meth.getLocalVariables().size());
        for (TLocalVariable tlvar : meth.getLocalVariables()) {
            LocalVariable lvar = (LocalVariable) tlvar;
            if (lvar.getName().equals("col")) {
                col = lvar;
            } else if (lvar.getName().equals("found")) {
                found = lvar;
            } else if (lvar.getName().equals("t")) {
                t = lvar;
            } else {
                fail("Unknown local variable:" + lvar.getName());
            }
        }
        assertNotNull(col);
        assertNotNull(found);
        assertNotNull(t);
        assertEquals("Object", t.getDeclaredType().getName());
    }

    @Test
    @Disabled("not applicable: VerveineJ without -alllocals keeps one local variable of WithLambda; here all are built")
    void testLambdaNotAllLocals() {
        Method meth = detect(model, Method.class, "WithLambda");
        assertNotNull(meth);

        assertEquals(1, meth.getLocalVariables().size());
        LocalVariable col = (LocalVariable) meth.getLocalVariables().iterator().next();
        assertEquals("col", col.getName());

        assertEquals(1, meth.getAccesses().size()); // access to "out" variable of System
    }

    @Test
    void testNestedLambdasLocalVariables() {
        FamixModel nested = parse("lambdas/NestedLambdas.java");
        // VerveineJ expected 2 (without -alllocals it does not build all the locals); here `collec`, `str` and `k`
        // (README, members and variables: the lambda parameters are LocalVariables, never Parameters)
        assertEquals(3, all(nested, LocalVariable.class).size());
        assertEquals(0, all(nested, Parameter.class).size());
    }

    @Test
    void testAccessInDeclaration() {
        assertEquals(15, all(model, Access.class).size());
    }

    @Test
    void testLocalVariables() {
        Method meth = detect(model, Method.class, "withLocalVariableInLambda");
        assertEquals(4, meth.getLocalVariables().size());
        for (TLocalVariable tlocalVar : meth.getLocalVariables()) {
            LocalVariable localVar = (LocalVariable) tlocalVar;
            switch (localVar.getName()) {
                case "s" -> assertEquals("String", localVar.getDeclaredType().getName());
                case "localValue" -> assertEquals("int", localVar.getDeclaredType().getName());
                case "ec" -> assertEquals("ExistingClass", localVar.getDeclaredType().getName());
                case "t" -> assertEquals("int", localVar.getDeclaredType().getName());
                default -> fail("Unknown local variable:" + localVar.getName());
            }
        }
    }
}
