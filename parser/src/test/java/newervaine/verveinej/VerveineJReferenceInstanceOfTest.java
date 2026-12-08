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
        // VerveineJ expected 2 (the literal "hello" and a String.class); the literal makes no Reference and
        // `instanceof String` is excluded (docs/entities/Reference.md, decisions on #18; README, behavioural associations)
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
