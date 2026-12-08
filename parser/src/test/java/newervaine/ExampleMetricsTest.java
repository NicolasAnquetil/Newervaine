package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the stored metrics of the five worked examples (docs/examples): the {@code numberOfLinesOfCode},
 * {@code cyclomaticComplexity} and {@code numberOfStatements} of each row that carries them, and no
 * {@code numberOfConditionals}. Entities of the examples without these metrics in the rows (the annotation type,
 * stubs, packages, the {@code <Initializer>} of the field initializers) must not have them.
 * Collaborators: {@link MetricRows}.
 */
class ExampleMetricsTest {

    private static void check(String example, Function<org.moosetechnology.model.famix.famixjavaentities.NamedEntity, Number> metric,
            String... expected) throws IOException {
        var model = TypeRows.parse(ExamplePackages.example(example));
        List<String> sorted = new ArrayList<>(List.of(expected));
        sorted.sort(null);
        assertEquals(sorted, MetricRows.rows(model, metric));
    }

    @Test
    void basicClassLines() throws IOException {
        check("01-basic-class", MetricRows.LINES, "Class Counter = 17", "Method Counter.Counter(String) = 3",
                "Method Counter.next() = 4", "Method Counter.describe() = 3");
    }

    @Test
    void inheritanceInterfacesLines() throws IOException {
        check("02-inheritance-interfaces", MetricRows.LINES, "Interface Named = 3", "Interface Pet = 1",
                "Class Animal = 3", "Class Dog = 9", "Method Named.name() = 1", "Method Animal.sound() = 1",
                "Method Dog.name() = 3", "Method Dog.sound() = 3");
    }

    @Test
    void genericsLines() throws IOException {
        check("03-generics", MetricRows.LINES, "ParametricClass Box = 16", "Class IntBox = 1",
                "Method Box.get() = 3", "ParametricMethod Box.pick(R) = 3", "Method Box.count() = 3");
    }

    @Test
    void annotationsExceptionsLines() throws IOException {
        check("04-annotations-exceptions", MetricRows.LINES, "Class Job = 12", "Exception JobException = 3",
                "Method Job.run() = 8", "Method Job.work() = 1", "Method JobException.JobException() = 1");
    }

    @Test
    void lambdasInnerClassesLines() throws IOException {
        check("05-lambdas-inner-classes", MetricRows.LINES, "Class Outer = 20", "Class Nested = 1",
                "Class Inner = 5", "Class Local = 1", "Class _Anonymous(Runnable) = 3",
                "Method Inner.bump() = 3", "Method Outer.run() = 8", "Method _Anonymous(Runnable).run() = 1");
    }

    @Test
    void basicClassComplexityAndStatements() throws IOException {
        check("01-basic-class", MetricRows.COMPLEXITY, "Method Counter.Counter(String) = 1",
                "Method Counter.next() = 1", "Method Counter.describe() = 1");
        check("01-basic-class", MetricRows.STATEMENTS, "Method Counter.Counter(String) = 1",
                "Method Counter.next() = 2", "Method Counter.describe() = 1");
    }

    @Test
    void inheritanceInterfacesComplexityAndStatements() throws IOException {
        check("02-inheritance-interfaces", MetricRows.COMPLEXITY, "Method Named.name() = 1",
                "Method Animal.sound() = 1", "Method Dog.name() = 1", "Method Dog.sound() = 1");
        check("02-inheritance-interfaces", MetricRows.STATEMENTS, "Method Named.name() = 0",
                "Method Animal.sound() = 0", "Method Dog.name() = 1", "Method Dog.sound() = 1");
    }

    @Test
    void genericsComplexityAndStatements() throws IOException {
        check("03-generics", MetricRows.COMPLEXITY, "Method Box.get() = 1", "ParametricMethod Box.pick(R) = 1",
                "Method Box.count() = 1");
        check("03-generics", MetricRows.STATEMENTS, "Method Box.get() = 1", "ParametricMethod Box.pick(R) = 1",
                "Method Box.count() = 1");
    }

    @Test
    void annotationsExceptionsComplexityAndStatements() throws IOException {
        check("04-annotations-exceptions", MetricRows.COMPLEXITY, "Method Job.run() = 2", "Method Job.work() = 1",
                "Method JobException.JobException() = 1");
        check("04-annotations-exceptions", MetricRows.STATEMENTS, "Method Job.run() = 3", "Method Job.work() = 0",
                "Method JobException.JobException() = 0");
    }

    @Test
    void lambdasInnerClassesComplexityAndStatements() throws IOException {
        check("05-lambdas-inner-classes", MetricRows.COMPLEXITY, "Method Inner.bump() = 1", "Method Outer.run() = 1",
                "Method _Anonymous(Runnable).run() = 1");
        check("05-lambdas-inner-classes", MetricRows.STATEMENTS, "Method Inner.bump() = 1", "Method Outer.run() = 4",
                "Method _Anonymous(Runnable).run() = 0");
    }

    @Test
    void numberOfConditionalsIsNeverSet() throws IOException {
        for (String example : List.of("01-basic-class", "02-inheritance-interfaces", "03-generics",
                "04-annotations-exceptions", "05-lambdas-inner-classes")) {
            check(example, MetricRows.CONDITIONALS);
        }
    }
}
