package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixtraits.*;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_AssociationSourceAnchors (#64), on
 * resources/association_source_anchors. Our parser always anchors the associations; VerveineJ's option
 * {@code -anchor} has no equivalent.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJAssociationSourceAnchorsTest {

    @Test
    void testAnchorAssocAddsSourceAnchorsToInheritanceImplementationAndEntityTyping() {
        // VerveineJ needs `-anchor assoc`; here the associations are anchored without an option
        FamixModel model = parse("association_source_anchors");

        Class child = detect(model, Class.class, "Child");
        assertNotNull(inheritanceTo(child, "Parent").getSourceAnchor());
        assertNotNull(implementationOf(child, "ParentInterface").getSourceAnchor());
        Interface childInterface = detect(model, Interface.class, "ChildInterface");
        assertNotNull(inheritanceTo(childInterface, "ParentInterface").getSourceAnchor());

        Attribute field = first(model, Attribute.class, "field");
        Method method = first(model, Method.class, "method");
        Parameter parameter = first(model, Parameter.class, "parameter");
        LocalVariable local = first(model, LocalVariable.class, "local");
        assertNotNull(field.getTyping().getSourceAnchor());
        assertNotNull(method.getTyping().getSourceAnchor());
        assertNotNull(parameter.getTyping().getSourceAnchor());
        assertNotNull(local.getTyping().getSourceAnchor());
    }

    @Test
    @Disabled("not applicable: VerveineJ's -anchor option (default: no anchor on associations); here the associations are always anchored")
    void testDefaultAnchorsDoNotAddSourceAnchorsToAssociations() {
        FamixModel model = parse("association_source_anchors");

        Class child = detect(model, Class.class, "Child");
        Attribute field = first(model, Attribute.class, "field");
        assertNull(inheritanceTo(child, "Parent").getSourceAnchor());
        assertNull(field.getTyping().getSourceAnchor());
    }

    private Inheritance inheritanceTo(TWithInheritances child, String superclassName) {
        for (TInheritance inheritance : child.getSuperInheritances()) {
            if (((TNamedEntity) inheritance.getSuperclass()).getName().equals(superclassName)) {
                return (Inheritance) inheritance;
            }
        }
        throw new AssertionError("Missing inheritance to " + superclassName);
    }

    private Implementation implementationOf(Class child, String interfaceName) {
        for (TImplementation implementation : child.getInterfaceImplementations()) {
            if (((TNamedEntity) implementation.getMyInterface()).getName().equals(interfaceName)) {
                return (Implementation) implementation;
            }
        }
        throw new AssertionError("Missing implementation of " + interfaceName);
    }
}
