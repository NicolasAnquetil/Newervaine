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
 * Purpose: tests ported from VerveineJ's VerveineJTest_Ser (#64), on resources/ser.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJSerTest {

    @Test
    void testDeclaredExceptions() {
        FamixModel model = parse("ser");
        Class myServiceImplClass = detect(model, Class.class, "MyServiceImpl");
        assertNotNull(myServiceImplClass);
        // VerveineJ expected 11: the 9 methods, the static <Initializer> and the default constructor, which has no
        // entity (G17, README: no default constructor)
        assertEquals(10, myServiceImplClass.getMethods().size());

        for (TMethod tm : myServiceImplClass.getMethods()) {
            if (!isTrue(((Method) tm).getIsInitializer())) {
                assertEquals(1, ((Method) tm).getDeclaredExceptions().size());
            }
        }
    }

    @Test
    void testCreateInheritanceForStubSuperInterface() {
        FamixModel model = parse("ser");
        Interface subIntfc = detect(model, Interface.class, "UseCaseIntf");
        assertNotNull(subIntfc);
        assertFalse(isTrue(subIntfc.getIsStub()));

        Interface superIntfc = detect(model, Interface.class, "Remote");
        assertNotNull(superIntfc);
        assertTrue(isTrue(superIntfc.getIsStub()));

        assertEquals(1, subIntfc.getSuperInheritances().size());
        assertEquals(superIntfc, subIntfc.getSuperInheritances().iterator().next().getSuperclass());
    }

    @Test
    void testImplementStub() {
        FamixModel model = parse("ser");
        Class launcherClass = detect(model, Class.class, "Launcher");
        assertNotNull(launcherClass);
        assertEquals(1, launcherClass.getInterfaceImplementations().size());
        for (TImplementation interface1 : launcherClass.getInterfaceImplementations()) {
            assertEquals("WebMvcConfigurer", ((Interface) interface1.getMyInterface()).getName());
        }
    }
}
