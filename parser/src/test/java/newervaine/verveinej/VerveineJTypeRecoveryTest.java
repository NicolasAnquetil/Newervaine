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
 * Purpose: test ported from VerveineJ's VerveineJTest_TypeRecovery (#64), on resources/type_recovery: a source
 * that declares java.util.RecoveredInterface and uses it in java.util.stream.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJTypeRecoveryTest {

    @Test
    void testRecoveredParameterizedInterfaceCanBeImplementedByLocalClass() {
        FamixModel model = parse("type_recovery");
        assertNotNull(detect(model, ParametricInterface.class, "RecoveredInterface"));

        assertTrue(named(model, Method.class, "next").stream()
                .anyMatch(method -> method.getParentType() != null
                        && ((TNamedEntity) method.getParentType()).getName().equals("LocalImplementation")),
                "The local implementation method should be modeled");
    }
}
