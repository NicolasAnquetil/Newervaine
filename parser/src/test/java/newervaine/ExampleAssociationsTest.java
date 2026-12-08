package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the rows (H, L, E, G rows and the exceptions of the Method rows) and the anchors of the structural
 * associations of the five worked examples (docs/examples): Inheritance, Implementation, EntityTyping, Import, and
 * the exceptions of the methods. Left for later slices, as in the examples: Access, Invocation, Reference; the
 * Parametric* associations and the Concretizations (a parameterized use gives the plain association for now);
 * the typings by a type parameter (no TypeParameter yet).
 * Collaborators: {@link AssociationRows}.
 */
class ExampleAssociationsTest {

    /** The rows of the given kinds (a row starts with its kind and a space) and their anchors, as sorted lists. */
    private static void check(String example, List<String> expectedRows, List<String> expectedAnchors,
            String... kinds) throws IOException {
        var model = TypeRows.parse(ExamplePackages.example(example));
        assertEquals(sorted(expectedRows), only(AssociationRows.rows(model), kinds));
        assertEquals(sorted(expectedAnchors), only(AssociationRows.anchorRows(model), kinds));
    }

    private static List<String> sorted(List<String> rows) {
        List<String> sorted = new ArrayList<>(rows);
        sorted.sort(null);
        return sorted;
    }

    private static List<String> only(List<String> rows, String... kinds) {
        List<String> kept = new ArrayList<>(rows);
        kept.removeIf(row -> List.of(kinds).stream().noneMatch(kind -> row.startsWith(kind + " ")));
        return kept;
    }

    @Test
    void inheritanceAndImplementationOfBasicClass() throws IOException {
        check("01-basic-class", List.of("Inheritance Counter -> Object"), List.of(),
                "Inheritance", "Implementation");
    }

    @Test
    void inheritanceAndImplementationOfInheritanceInterfaces() throws IOException {
        String named = "zoo/Named.java";
        String animal = "zoo/Animal.java";
        check("02-inheritance-interfaces", List.of(
                "Inheritance Pet -> Named",
                "Inheritance Dog -> Animal",
                "Inheritance Animal -> Object",
                "Implementation Animal -> Named",
                "Implementation Animal -> Serializable"), List.of(
                "Inheritance Pet -> Named " + named + " 84-88 UTF-8",
                "Inheritance Dog -> Animal " + animal + " 142-147 UTF-8",
                "Implementation Animal -> Named " + animal + " 55-59 UTF-8",
                "Implementation Animal -> Serializable " + animal + " 62-81 UTF-8"),
                "Inheritance", "Implementation");
    }

    @Test
    void inheritanceAndImplementationOfGenerics() throws IOException {
        // H1 is a ParametricInheritance in the example: a plain Inheritance until the generics slice
        check("03-generics", List.of(
                "Inheritance IntBox -> Box",
                "Inheritance Box -> Object"), List.of(
                "Inheritance IntBox -> Box util/Box.java 322-333 UTF-8"),
                "Inheritance", "Implementation");
    }

    @Test
    void inheritanceAndImplementationOfAnnotationsExceptions() throws IOException {
        check("04-annotations-exceptions", List.of(
                "Inheritance JobException -> Exception",
                "Inheritance Job -> Object"), List.of(
                "Inheritance JobException -> Exception app/Job.java 296-304 UTF-8"),
                "Inheritance", "Implementation");
    }

    @Test
    void inheritanceAndImplementationOfLambdasInnerClasses() throws IOException {
        check("05-lambdas-inner-classes", List.of(
                "Inheritance Outer -> Object",
                "Inheritance Nested -> Object",
                "Inheritance Inner -> Object",
                "Inheritance Local -> Object",
                "Inheritance _Anonymous(Runnable) -> Object",
                "Implementation _Anonymous(Runnable) -> Runnable"), List.of(
                "Implementation _Anonymous(Runnable) -> Runnable ui/Outer.java 280-287 UTF-8"),
                "Inheritance", "Implementation");
    }
}
