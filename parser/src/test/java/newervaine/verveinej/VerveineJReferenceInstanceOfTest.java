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
 * Purpose: tests ported from VerveineJ's VerveineJTest_ReferenceInstanceOf (#64), on resources/instanceOf.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJReferenceInstanceOfTest {

    @Test
    void testReferenceToString() {
        FamixModel model = parse("instanceOf");
        Class stringClass = detect(model, Class.class, "String");
        // VerveineJ expected 2 (its comment names the literal "hello" and a String.class, which the source does not
        // have: it has `a instanceof String`); a literal and an instanceof are not References (README, behavioural associations)
        assertEquals(0, stringClass.getIncomingReferences().size());
    }

    @Test
    void testExistingException() {
        FamixModel model = parse("instanceOf");
        org.moosetechnology.model.famix.famixjavaentities.Exception exception =
                detect(model, org.moosetechnology.model.famix.famixjavaentities.Exception.class, "SeditException");
        assertNotNull(exception);
    }
}
