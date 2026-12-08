package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the Type rows and the type anchors (S rows) of the five worked examples (docs/examples) hold for the
 * parser's model: kind, name, isStub, visibility, modifiers, containers.
 * The members and variables are in {@link ExampleMembersTest}. The TypeParameters (T, R, E of example 3) are here;
 * the annotation instances are in {@link ExampleAnnotationsTest}.
 * Collaborators: {@link TypeRows}.
 */
class ExampleTypesTest {

    private static final String JAVA_LANG = "parentPackage=java.lang typeContainer=Package:java.lang";

    private static void check(String example, Set<String> expectedTypes, Set<String> expectedAnchors)
            throws IOException {
        var model = TypeRows.parse(ExamplePackages.example(example));
        // sorted lists, not sets: an entity created twice would show as a duplicate row
        assertEquals(new ArrayList<>(new TreeSet<>(expectedTypes)), TypeRows.typeRows(model));
        assertEquals(new ArrayList<>(new TreeSet<>(expectedAnchors)), TypeRows.anchorRows(model));
    }

    @Test
    void basicClass() throws IOException {
        check("01-basic-class", Set.of(
                "Class String stub | " + JAVA_LANG,
                "PrimitiveType int stub |",
                "Class Counter public | parentPackage=shop typeContainer=Package:shop",
                "Class Object stub | " + JAVA_LANG),
                Set.of("Counter shop/Counter.java 16-315 UTF-8"));
    }

    @Test
    void inheritanceInterfaces() throws IOException {
        check("02-inheritance-interfaces", Set.of(
                "Interface Serializable stub | parentPackage=java.io typeContainer=Package:java.io",
                "Class String stub | " + JAVA_LANG,
                "Class System stub | " + JAVA_LANG,
                "Class Object stub | " + JAVA_LANG,
                "Interface Named public | parentPackage=zoo typeContainer=Package:zoo",
                "Interface Pet package | parentPackage=zoo typeContainer=Package:zoo",
                "Class Animal public abstract | parentPackage=zoo typeContainer=Package:zoo",
                "Class Dog package | parentPackage=zoo typeContainer=Package:zoo"),
                Set.of("Named zoo/Named.java 15-59 UTF-8",
                        "Pet zoo/Named.java 62-92 UTF-8",
                        "Animal zoo/Animal.java 15-121 UTF-8",
                        "Dog zoo/Animal.java 124-291 UTF-8"));
    }

    @Test
    void generics() throws IOException {
        check("03-generics", Set.of(
                "Class Number stub | " + JAVA_LANG,
                "Class Integer stub | " + JAVA_LANG,
                "Class Object stub | " + JAVA_LANG,
                "ParametricInterface List stub | parentPackage=java.util typeContainer=Package:java.util",
                "PrimitiveType int stub |",
                "ParametricClass Box public | parentPackage=util typeContainer=Package:util",
                "Class IntBox package | parentPackage=util typeContainer=Package:util",
                "TypeParameter E stub | typeContainer=ParametricInterface:List",
                "TypeParameter T | typeContainer=ParametricClass:Box",
                "TypeParameter R | typeContainer=Method:pick(R)"),
                Set.of("Box util/Box.java 40-298 UTF-8",
                        "IntBox util/Box.java 301-337 UTF-8",
                        "T util/Box.java 57-72 UTF-8",
                        "R util/Box.java 188-188 UTF-8"));
    }

    @Test
    void typeParametersOfGenericsHaveTheirGenericEntityAndUpperBound() throws IOException {
        var model = TypeRows.parse(ExamplePackages.example("03-generics"));
        var rows = new java.util.TreeSet<String>();
        for (var each : model.repository().all(org.moosetechnology.model.famix.famixjavaentities.TypeParameter.class)) {
            var generic = each.getGenericEntity();
            rows.add(each.getName() + " of " + generic.getClass().getSimpleName() + " "
                    + (generic instanceof org.moosetechnology.model.famix.famixjavaentities.Method method
                            ? method.getSignature()
                            : ((org.moosetechnology.model.famix.famixjavaentities.Type) generic).getName())
                    + " upperBound=" + ((org.moosetechnology.model.famix.famixjavaentities.Type) each.getUpperBound()).getName());
        }
        assertEquals(Set.of("E of ParametricInterface List upperBound=Object", "T of ParametricClass Box upperBound=Number",
                "R of ParametricMethod pick(R) upperBound=Object"), rows);
    }

    @Test
    void annotationsExceptions() throws IOException {
        check("04-annotations-exceptions", Set.of(
                "Class String stub | " + JAVA_LANG,
                "Exception Exception stub | " + JAVA_LANG,
                "Exception IllegalStateException stub | " + JAVA_LANG,
                "PrimitiveType int stub |",
                "PrimitiveType void stub |",
                "AnnotationType Retry public | parentPackage=app annotationTypesContainer=Package:app",
                "Class Job public | parentPackage=app typeContainer=Package:app",
                "Exception JobException package | parentPackage=app typeContainer=Package:app",
                "Class Object stub | " + JAVA_LANG),
                Set.of("Retry app/Retry.java 15-94 UTF-8",
                        "Job app/Job.java 15-266 UTF-8",
                        "JobException app/Job.java 269-331 UTF-8"));
    }

    @Test
    void lambdasInnerClasses() throws IOException {
        check("05-lambdas-inner-classes", Set.of(
                "Interface Runnable stub | " + JAVA_LANG,
                "PrimitiveType int stub |",
                "PrimitiveType void stub |",
                "Class Object stub | " + JAVA_LANG,
                "Class Outer public | parentPackage=ui typeContainer=Package:ui",
                "Class Nested package static | typeContainer=Class:Outer",
                "Class Inner package | typeContainer=Class:Outer",
                // local and anonymous classes: typeContainer is the enclosing method
                "Class Local package | typeContainer=Method:run()",
                "Class _Anonymous(Runnable) | typeContainer=Method:run()"),
                Set.of("Outer ui/Outer.java 14-361 UTF-8",
                        "Nested ui/Outer.java 63-85 UTF-8",
                        "Inner ui/Outer.java 92-173 UTF-8",
                        "Local ui/Outer.java 201-215 UTF-8",
                        "_Anonymous(Runnable) ui/Outer.java 276-335 UTF-8"));
    }
}
