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
 * Purpose: tests ported from VerveineJ's VerveineJTest_JDKImport (#64), on resources/jdk_import (written for this
 * port: VerveineJ reads its own copy of String and Object from a directory that is not among its test resources).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJJDKImportTest {

    private Class declaringTypeOfFirstCall(FamixModel model) {
        Class clazz = detect(model, Class.class, "Toto");
        TMethod[] methods = clazz.getMethods().toArray(new TMethod[0]);
        assertEquals(1, methods.length);
        TInvocation[] outgoingInvocations = methods[0].getOutgoingInvocations().toArray(new TInvocation[0]);
        TInvocable[] candidates = outgoingInvocations[0].getCandidates().toArray(new TInvocable[0]);
        return (Class) ((TMethod) candidates[0]).getParentType();
    }

    @Test
    void testReferenceToJavaLangClassIsStubWithoutJDK() {
        FamixModel model = parse("jdk_import/javalanguser");
        assertTrue(isTrue(declaringTypeOfFirstCall(model).getIsStub()));
    }

    @Test
    void testLoadOurJDKStringClass() {
        FamixModel model = parse("jdk_import/java/lang/String.java");
        Class ourString = detect(model, Class.class, "String");
        assertFalse(isTrue(ourString.getIsStub()));
        assertEquals("jdk_import/java/lang/String.java", ((IndexedFileAnchor) ourString.getSourceAnchor()).getFileName());
        assertEquals(1, named(model, Class.class, "String").size());
    }

    @Test
    void testLoadOurJDKObjectClass() {
        FamixModel model = parse("jdk_import/java/lang/Object.java");
        assertEquals(1, named(model, Class.class, "Object").size());
        Class ourObject = detect(model, Class.class, "Object");
        assertFalse(isTrue(ourObject.getIsStub()));
        assertEquals("jdk_import/java/lang/Object.java", ((IndexedFileAnchor) ourObject.getSourceAnchor()).getFileName());
    }

    // VerveineJ runs the three following tests with `-jdkMode -1.7`: `--java 1.7` here (with a module system, Java 9 and
    // later, JDT refuses java.lang sources next to java.base). The files are read in path order: the order of the
    // two tests (String first or second) is not observable here, both are kept.
    @Test
    void testHasRefToExternalClassLoadingStringFirst() {
        FamixModel model = parseAtJavaLevel("1.7", java.util.List.of("jdk_import/java/lang/String.java",
                "jdk_import/java/lang/Object.java", "jdk_import/javalanguser/Toto.java"));
        assertEquals(1, named(model, Class.class, "String").size());
        assertEquals(detect(model, Class.class, "String"), declaringTypeOfFirstCall(model));
    }

    @Test
    void testHasRefToExternalClassLoadingStringSecond() {
        FamixModel model = parseAtJavaLevel("1.7", java.util.List.of("jdk_import/javalanguser/Toto.java",
                "jdk_import/java/lang/String.java", "jdk_import/java/lang/Object.java"));
        assertEquals(1, named(model, Class.class, "String").size());
        assertEquals(detect(model, Class.class, "String"), declaringTypeOfFirstCall(model));
    }

    @Test
    void testHasSuperclassRefToOurObject() {
        FamixModel model = parseAtJavaLevel("1.7", java.util.List.of("jdk_import/java/lang/String.java",
                "jdk_import/java/lang/Object.java", "jdk_import/javalanguser/Toto.java"));
        Class ourObject = detect(model, Class.class, "Object");
        Class clazz = detect(model, Class.class, "Toto");
        TInheritance[] inheritances = clazz.getSuperInheritances().toArray(new TInheritance[0]);
        assertEquals(1, inheritances.length);
        assertEquals(ourObject, inheritances[0].getSuperclass());
    }
}
