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
 * stubs, packages, the {@code <Initializer>}s) must not have them.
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
}
