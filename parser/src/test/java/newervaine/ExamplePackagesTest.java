package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the Package rows of the five worked examples (docs/examples) hold for the parser's model.
 * The analysed packages (isStub=false) and the packages of the library stub types (isStub=true, nested:
 * {@code java} then {@code java.lang}).
 * Collaborators: {@link ExamplePackages}.
 */
class ExamplePackagesTest {

    private static void check(String example, Map<String, Boolean> expected) throws IOException {
        Map<String, Boolean> packages = ExamplePackages.packagesOf(ExamplePackages.parse(ExamplePackages.example(example)));
        assertEquals(expected, packages);
    }

    @Test
    void basicClass() throws IOException {
        check("01-basic-class", Map.of("shop", false, "java", true, "java.lang", true));
    }

    @Test
    void inheritanceInterfaces() throws IOException {
        check("02-inheritance-interfaces",
                Map.of("zoo", false, "java", true, "java.io", true, "java.lang", true));
    }

    @Test
    void generics() throws IOException {
        // java.util (stub, parent java) is a different Package from the analysed util
        check("03-generics", Map.of("util", false, "java", true, "java.lang", true, "java.util", true));
    }

    @Test
    void annotationsExceptions() throws IOException {
        check("04-annotations-exceptions", Map.of("app", false, "java", true, "java.lang", true));
    }

    @Test
    void lambdasInnerClasses() throws IOException {
        check("05-lambdas-inner-classes", Map.of("ui", false, "java", true, "java.lang", true));
    }
}
