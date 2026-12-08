package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixtraits.*;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_ClassRef (#64), on resources/class_ref.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJClassRefTest {

    private final FamixModel model = parse("class_ref");

    @Test
    void testHasRefToExternalClass() {
        Class clazz = detect(model, Class.class, "ExternalClass");
        assertNotNull(clazz);
        // VerveineJ expected 5; the cast and the instanceof are not References (docs/entities/Reference.md,
        // decisions on #18; README, behavioural associations): the class literal, the static attribute, the static call
        assertEquals(3, clazz.getIncomingReferences().size());
    }

    private void assertNoReferenceToExternalClass(String methodName) {
        Method meth = detect(model, Method.class, methodName);
        assertNotNull(meth);
        // VerveineJ expected one Reference to ExternalClass; casts and instanceof are not References
        // (docs/entities/Reference.md, decisions on #18; README, behavioural associations)
        assertEquals(0, meth.getOutgoingReferences().size());
    }

    private void assertSingleReferenceToExternalClass(String methodName) {
        Method meth = detect(model, Method.class, methodName);
        assertNotNull(meth);
        assertEquals(1, meth.getOutgoingReferences().size());
        Class clazz = (Class) ((Reference) meth.getOutgoingReferences().iterator().next()).getReferredEntity();
        assertEquals("ExternalClass", clazz.getName());
    }

    @Test
    void testReferenceThroughClassAttribute() {
        assertSingleReferenceToExternalClass("method_classAttributeReference");
    }

    @Test
    void testReferenceThroughStaticAttribute() {
        assertSingleReferenceToExternalClass("method_staticAttributeReference");
    }

    @Test
    void testReferenceThroughStaticMethod() {
        assertSingleReferenceToExternalClass("method_staticMethodReference");
    }

    @Test
    void testReferenceThroughCast() {
        assertNoReferenceToExternalClass("method_castReference");
    }

    @Test
    void testReferenceThroughInstanceof() {
        assertNoReferenceToExternalClass("method_instanceofReference");
    }
}
