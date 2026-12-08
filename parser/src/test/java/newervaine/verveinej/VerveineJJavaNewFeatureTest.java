package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixtraits.*;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_JavaNewFeature (#64), on resources/java_new_features
 * (one file per test, as VerveineJ parses single files).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJJavaNewFeatureTest {

    // A record gets no entity, nor its members, nor its comment (decision on #19; README, types and stubs): VerveineJ
    // expected a final Class ARecord with a constructor, two private final attributes and the Javadoc comment.

    @Test
    void testRecordsAreFinalClasses() {
        FamixModel model = parse("java_new_features/ARecord.java");
        assertNull(detect(model, Class.class, "ARecord"));
    }

    @Test
    void testRecordConstructor() {
        FamixModel model = parse("java_new_features/ARecord.java");
        assertEquals(0, named(model, Method.class, "ARecord").size());
    }

    @Test
    void testRecordsHasPrivateFinalAttributes() {
        FamixModel model = parse("java_new_features/ARecord.java");
        assertEquals(0, all(model, Attribute.class).size());
    }

    @Test
    void testRecordComment() {
        FamixModel model = parse("java_new_features/ARecord.java");
        assertEquals(0, all(model, Comment.class).size());
    }

    @Test
    void testColonColonCreatesInvocation() {
        FamixModel model = parse("java_new_features/ColonColon.java");
        Method meth = detect(model, Method.class, "printIt");
        assertNotNull(meth);
        // VerveineJ expected 1: `this::printIt` is not an Invocation (docs/entities/Invocation.md, method references)
        assertEquals(0, meth.getIncomingInvocations().size());
    }
}
