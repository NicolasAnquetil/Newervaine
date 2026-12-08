package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_ImplicitVarBinding (#64), on resources/ad_hoc and
 * resources/generics. The first three tests of VerveineJ check its internal class ImplicitVarBinding.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJImplicitVarBindingTest {

    @Test
    @Disabled("not applicable: tests VerveineJ's internal class ImplicitVarBinding (one instance per method and name)")
    void testUniqForMethod() {
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's internal class ImplicitVarBinding (one instance per method and name)")
    void testDiffForMethods() {
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's internal class ImplicitVarBinding (this differs from super)")
    void testSefDiffSuper() {
    }

    @Test
    void testImplicitVariableProperties() {
        FamixModel model = parse("ad_hoc/ImplicitVariableProperties.java");

        Class child = detect(model, Class.class, "ImplicitVariableChild");
        Class parent = detect(model, Class.class, "ImplicitVariableParent");
        Method method = detect(model, Method.class, "method");
        ImplicitVariable thisVariable = null;
        ImplicitVariable superVariable = null;
        for (ImplicitVariable variable : all(model, ImplicitVariable.class)) {
            if (variable.getParentBehaviouralEntity() == method) {
                if ("this".equals(variable.getName())) {
                    thisVariable = variable;
                } else if ("super".equals(variable.getName())) {
                    superVariable = variable;
                }
            }
        }

        assertNotNull(thisVariable);
        assertNotNull(superVariable);
        assertFalse(isTrue(thisVariable.getIsStub()));
        assertFalse(isTrue(superVariable.getIsStub()));
        // VerveineJ expected both declared types to be the child class. An ImplicitVariable has no EntityTyping (README,
        // structural associations, EntityTyping): its type is the class of its method for `this`, and the superclass of
        // that class for `super` (ImplicitVariable.md, `declaredType`)
        assertNull(thisVariable.getTyping());
        assertNull(superVariable.getTyping());
        assertSame(child, method.getParentType());
        assertSame(parent, ((TInheritance) child.getSuperInheritances().iterator().next()).getSuperclass());

        for (TInvocation invocation : method.getOutgoingInvocations()) {
            if (invocation.getReceiver() == superVariable) {
                assertSame(parent, ((Method) invocation.getCandidates().iterator().next()).getParentType());
                return;
            }
        }
        fail("No invocation on super");
    }

    @Test
    void testAccessesInvocationsFromParse() {
        FamixModel model = parse("generics/Dictionary.java");

        List<ImplicitVariable> implicits = all(model, ImplicitVariable.class);
        // VerveineJ expected 4 ImplicitVariables, one more for each method that calls a method of its own class
        // (testMethodRettype, ensureFamixEntity: `createFamixEntity(...)` has `this` as receiver): the keyword is
        // not written there, so no ImplicitVariable (README, members and variables: one `this` per method where the
        // keyword is written)
        assertEquals(2, implicits.size());

        for (ImplicitVariable variable : implicits) {
            switch (((TNamedEntity) variable.getParentBehaviouralEntity()).getName()) {
                case "Dictionary":
                    // `this.famixRepo = ..`, three `this.mapX = ..` and `this.mapBind.isEmpty()`
                    assertEquals(5, variable.getIncomingAccesses().size());
                    assertEquals(0, variable.getReceivingInvocations().size());
                    break;
                case "createFamixEntity":
                    assertEquals(1, variable.getIncomingAccesses().size());
                    // VerveineJ expected 1: `mapEntityToName(name, fmx)` has no receiver here (README, behavioural
                    // associations: none for `m()`)
                    assertEquals(0, variable.getReceivingInvocations().size());
                    break;
                default:
                    fail("Unknown ImplicitVariable owner: " + ((TNamedEntity) variable.getParentBehaviouralEntity()).getName());
            }
        }
    }
}
