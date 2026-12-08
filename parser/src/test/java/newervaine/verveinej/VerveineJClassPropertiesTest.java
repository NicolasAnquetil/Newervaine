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
 * Purpose: tests ported from VerveineJ's VerveineJTest_ClassProperties (#64), on resources/classproperties.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJClassPropertiesTest {

    private Method method(String name) {
        return detect(parse("classproperties"), Method.class, name);
    }

    @Test
    void testImplicitAbstractInterfaceMethodIsAbstract() {
        Method m = method("implicitAbstractMethod");
        assertTrue(isTrue(m.getIsAbstract()));
    }

    @Test
    void testExplicitAbstractInterfaceMethodIsAbstract() {
        Method m = method("explicitAbstractMethod");
        assertTrue(isTrue(m.getIsAbstract()));
    }

    @Test
    void testInterfaceMethodWithBodyIsNotAbstract() {
        Method m = method("methodWithBody");
        assertFalse(isTrue(m.getIsAbstract()));
    }

    @Test
    void testImplicitAbstractInterfaceMethodDefaultVisibilityIsPublic() {
        Method m = method("implicitAbstractMethod");
        assertEquals("public",m.getVisibility());
    }

    @Test
    void testExplicitAbstractInterfaceMethodDefaultVisibilityIsPublic() {
        Method m = method("explicitAbstractMethod");
        assertEquals("public",m.getVisibility());
    }

    @Test
    void testInterfaceMethodWithBodyDefaultVisibilityIsPublic() {
        Method m = method("methodWithBody");
        assertEquals("public",m.getVisibility());
    }
}
