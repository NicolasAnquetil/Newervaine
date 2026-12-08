package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the rows (H, L, E, G, X, I, R rows and the exceptions of the Method rows) and the anchors of the
 * associations of the five worked examples (docs/examples): Inheritance, Implementation, EntityTyping, Import, Access,
 * Invocation, Reference, and the exceptions of the methods. The Parametric* associations and their
 * Concretizations (H1, E2, C1, C2 of example 3) are here. Left for a later slice, as in the examples: the annotation uses (so no Access in them); the metrics.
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
        // H1 is a ParametricInheritance; H2, the implicit Inheritance to Object, is plain
        check("03-generics", List.of(
                "Inheritance IntBox -> Box parametric",
                "Inheritance Box -> Object"), List.of(
                "Inheritance IntBox -> Box parametric util/Box.java 322-333 UTF-8"),
                "Inheritance", "Implementation");
    }

    @Test
    void concretizationsOfGenerics() throws IOException {
        // C1 (IntBox extends Box<Integer>: T by Integer) and C2 (List<T>: E by the type parameter T), anchored on the
        // type argument as written
        check("03-generics", List.of(
                "Concretization [Inheritance IntBox -> Box parametric] T of Box by Integer",
                "Concretization [EntityTyping Attribute Box.items -> List parametric] E of List by T"), List.of(
                "Concretization [Inheritance IntBox -> Box parametric] T of Box by Integer util/Box.java 326-332 UTF-8",
                "Concretization [EntityTyping Attribute Box.items -> List parametric] E of List by T util/Box.java 115-115 UTF-8"),
                "Concretization");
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

    @Test
    void typingsOfBasicClass() throws IOException {
        String file = "shop/Counter.java";
        check("01-basic-class", List.of(
                "EntityTyping Attribute Counter.count -> int",
                "EntityTyping Attribute Counter.label -> String",
                "EntityTyping Parameter Counter.Counter(String).label -> String",
                "EntityTyping Method Counter.next() -> int",
                "EntityTyping Method Counter.describe() -> String"), List.of(
                "EntityTyping Attribute Counter.count -> int " + file + " 51-53 UTF-8",
                "EntityTyping Attribute Counter.label -> String " + file + " 84-89 UTF-8",
                "EntityTyping Parameter Counter.Counter(String).label -> String " + file + " 118-123 UTF-8",
                "EntityTyping Method Counter.next() -> int " + file + " 180-182 UTF-8",
                "EntityTyping Method Counter.describe() -> String " + file + " 260-265 UTF-8"),
                "EntityTyping");
    }

    @Test
    void typingsOfInheritanceInterfaces() throws IOException {
        String named = "zoo/Named.java";
        String animal = "zoo/Animal.java";
        check("02-inheritance-interfaces", List.of(
                "EntityTyping Method Named.name() -> String",
                "EntityTyping Method Animal.sound() -> String",
                "EntityTyping Method Dog.name() -> String",
                "EntityTyping Method Dog.sound() -> String"), List.of(
                "EntityTyping Method Named.name() -> String " + named + " 44-49 UTF-8",
                "EntityTyping Method Animal.sound() -> String " + animal + " 105-110 UTF-8",
                "EntityTyping Method Dog.name() -> String " + animal + " 162-167 UTF-8",
                "EntityTyping Method Dog.sound() -> String " + animal + " 229-234 UTF-8"),
                "EntityTyping");
    }

    @Test
    void typingsOfGenerics() throws IOException {
        // E2 is a ParametricEntityTyping, the others plain (E1, E3, E4, E5 by a TypeParameter)
        String file = "util/Box.java";
        check("03-generics", List.of(
                "EntityTyping Attribute Box.value -> T",
                "EntityTyping Attribute Box.items -> List parametric",
                "EntityTyping Method Box.get() -> T",
                "EntityTyping ParametricMethod Box.pick(R) -> R",
                "EntityTyping Parameter Box.pick(R).other -> R",
                "EntityTyping Method Box.count() -> int"), List.of(
                "EntityTyping Attribute Box.value -> T " + file + " 89-89 UTF-8",
                "EntityTyping Attribute Box.items -> List parametric " + file + " 110-116 UTF-8",
                "EntityTyping Method Box.get() -> T " + file + " 137-137 UTF-8",
                "EntityTyping ParametricMethod Box.pick(R) -> R " + file + " 191-191 UTF-8",
                "EntityTyping Parameter Box.pick(R).other -> R " + file + " 198-198 UTF-8",
                "EntityTyping Method Box.count() -> int " + file + " 249-251 UTF-8"),
                "EntityTyping");
    }

    @Test
    void typingsOfAnnotationsExceptions() throws IOException {
        String retry = "app/Retry.java";
        String job = "app/Job.java";
        check("04-annotations-exceptions", List.of(
                "EntityTyping AnnotationTypeAttribute Retry.times -> int",
                "EntityTyping AnnotationTypeAttribute Retry.reason -> String",
                "EntityTyping Method Job.run() -> void",
                "EntityTyping Method Job.work() -> void",
                "EntityTyping LocalVariable Job.run().e -> IllegalStateException"), List.of(
                "EntityTyping AnnotationTypeAttribute Retry.times -> int " + retry + " 45-47 UTF-8",
                "EntityTyping AnnotationTypeAttribute Retry.reason -> String " + retry + " 62-67 UTF-8",
                "EntityTyping Method Job.run() -> void " + job + " 80-83 UTF-8",
                "EntityTyping Method Job.work() -> void " + job + " 250-253 UTF-8",
                "EntityTyping LocalVariable Job.run().e -> IllegalStateException " + job + " 164-184 UTF-8"),
                "EntityTyping");
    }

    @Test
    void typingsOfLambdasInnerClasses() throws IOException {
        String file = "ui/Outer.java";
        check("05-lambdas-inner-classes", List.of(
                "EntityTyping Attribute Outer.total -> int",
                "EntityTyping Method Inner.bump() -> void",
                "EntityTyping Method Outer.run() -> void",
                "EntityTyping Method _Anonymous(Runnable).run() -> void",
                "EntityTyping LocalVariable Outer.run().r -> Runnable",
                "EntityTyping LocalVariable Outer.run().a -> Runnable"), List.of(
                "EntityTyping Attribute Outer.total -> int " + file + " 47-49 UTF-8",
                "EntityTyping Method Inner.bump() -> void " + file + " 114-117 UTF-8",
                "EntityTyping Method Outer.run() -> void " + file + " 180-183 UTF-8",
                "EntityTyping Method _Anonymous(Runnable).run() -> void " + file + " 312-315 UTF-8",
                "EntityTyping LocalVariable Outer.run().r -> Runnable " + file + " 225-232 UTF-8",
                "EntityTyping LocalVariable Outer.run().a -> Runnable " + file + " 263-270 UTF-8"),
                "EntityTyping");
    }

    @Test
    void importsOfGenerics() throws IOException {
        // G1 and G2: one Import per top-level type of the file (Box, IntBox), the same anchor each
        String file = "util/Box.java";
        check("03-generics", List.of("Import Box -> List", "Import IntBox -> List"), List.of(
                "Import Box -> List " + file + " 16-37 UTF-8",
                "Import IntBox -> List " + file + " 16-37 UTF-8"), "Import");
    }

    @Test
    void theOtherExamplesHaveNoImport() throws IOException {
        for (String example : List.of("01-basic-class", "02-inheritance-interfaces", "04-annotations-exceptions",
                "05-lambdas-inner-classes")) {
            check(example, List.of(), List.of(), "Import");
        }
    }

    @Test
    void exceptionsOfAnnotationsExceptions() throws IOException {
        check("04-annotations-exceptions", List.of(
                "Method Job.run() declares JobException",
                "Method Job.run() catches IllegalStateException",
                "Method Job.run() throws JobException"), List.of(), "Method");
    }

    @Test
    void theOtherExamplesDeclareThrowAndCatchNothing() throws IOException {
        for (String example : List.of("01-basic-class", "02-inheritance-interfaces", "03-generics",
                "05-lambdas-inner-classes")) {
            check(example, List.of(), List.of(), "Method");
        }
    }

    @Test
    void theOtherExamplesUseNoParameterizedType() throws IOException {
        for (String example : List.of("01-basic-class", "02-inheritance-interfaces", "04-annotations-exceptions",
                "05-lambdas-inner-classes")) {
            var model = TypeRows.parse(ExamplePackages.example(example));
            assertEquals(List.of(), AssociationRows.rows(model).stream()
                    .filter(row -> row.endsWith(" parametric") || row.startsWith("Concretization ")).toList(), example);
        }
    }

    private static List<String> withAnchors(String file, List<String> rows, String... positions) {
        List<String> anchored = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            anchored.add(rows.get(i) + " " + file + " " + positions[i] + " UTF-8");
        }
        return anchored;
    }

    @Test
    void accessesInvocationsReferencesOfBasicClass() throws IOException {
        // X1 to X8 and I1; the constructor call has no Reference (no new), label.trim() no Reference
        List<String> rows = List.of(
                "Access Counter.<Initializer>() -> Attribute Counter.count write",
                "Access Counter.Counter(String) -> Attribute Counter.label write",
                "Access Counter.Counter(String) -> Parameter Counter.Counter(String).label",
                "Access Counter.Counter(String) -> ImplicitVariable Counter.Counter(String).this",
                "Access Counter.next() -> Attribute Counter.count write",
                "Access Counter.next() -> Attribute Counter.count",
                "Access Counter.next() -> Attribute Counter.count",
                "Access Counter.describe() -> Attribute Counter.label",
                "Invocation Counter.describe() receiver Attribute Counter.label trim() -> Method String.trim()");
        check("01-basic-class", rows, withAnchors("shop/Counter.java", rows,
                "55-59", "147-151", "155-159", "142-145", "201-205", "209-213", "235-239", "295-299", "295-306"),
                "Access", "Invocation", "Reference");
    }

    @Test
    void accessesInvocationsReferencesOfInheritanceInterfaces() throws IOException {
        List<String> rows = List.of(
                "Access Dog.name() -> ImplicitVariable Dog.name().super",
                "Invocation Dog.name() receiver ImplicitVariable Dog.name().super toString() -> Method Object.toString()",
                "Invocation Dog.sound() receiver System lineSeparator() -> Method System.lineSeparator()",
                "Reference Dog.sound() -> System");
        check("02-inheritance-interfaces", rows, withAnchors("zoo/Animal.java", rows,
                "193-197", "193-208", "261-282", "261-266"), "Access", "Invocation", "Reference");
    }

    @Test
    void accessesInvocationsReferencesOfGenerics() throws IOException {
        List<String> rows = List.of(
                "Access Box.get() -> Attribute Box.value",
                "Access Box.pick(R) -> Parameter Box.pick(R).other",
                "Access Box.count() -> Attribute Box.items",
                "Invocation Box.count() receiver Attribute Box.items size() -> Method List.size()");
        check("03-generics", rows, withAnchors("util/Box.java", rows, "162-166", "224-228", "278-282", "278-289"),
                "Access", "Invocation", "Reference");
    }

    @Test
    void accessesInvocationsReferencesOfAnnotationsExceptions() throws IOException {
        List<String> rows = List.of(
                "Invocation Job.run() work() -> Method Job.work()",
                "Invocation Job.run() JobException() -> Method JobException.JobException()",
                "Reference Job.run() -> JobException");
        check("04-annotations-exceptions", rows, withAnchors("app/Job.java", rows, "139-144", "213-224", "213-224"),
                "Access", "Invocation", "Reference");
    }

    @Test
    void accessesInvocationsReferencesOfLambdasInnerClasses() throws IOException {
        List<String> rows = List.of(
                "Access Inner.bump() -> Attribute Outer.total write",
                "Access Inner.bump() -> Attribute Outer.total",
                "Access Outer.run() -> Attribute Outer.total write",
                "Access Outer.run() -> LocalVariable Outer.run().r write",
                "Access Outer.run() -> LocalVariable Outer.run().a write",
                "Access Outer.run() -> LocalVariable Outer.run().r",
                "Invocation Outer.run() receiver LocalVariable Outer.run().r run() -> Method Runnable.run()",
                "Reference Outer.run() -> Runnable");
        check("05-lambdas-inner-classes", rows, withAnchors("ui/Outer.java", rows,
                "140-144", "148-152", "244-248", "234-234", "272-272", "346-346", "346-352", "280-287"),
                "Access", "Invocation", "Reference");
    }
}
