package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the Package rows of the five worked examples (docs/examples) hold for the parser's model.
 * Only the analysed packages (isStub=false) are expected for now. Left for a later slice, with the
 * stubs of library entities: java and java.lang (examples 1, 3, 4, 5), java, java.io, java.lang (example 2),
 * java, java.lang, java.util (example 3), all with isStub=true.
 * Collaborators: {@link ExamplePackages}.
 */
class ExamplePackagesTest {

    private static void check(String example, String analysedPackage) throws IOException {
        Map<String, Boolean> packages = ExamplePackages.packagesOf(ExamplePackages.parse(ExamplePackages.example(example)));
        assertEquals(Map.of(analysedPackage, false), packages);
    }

    @Test
    void basicClass() throws IOException {
        check("01-basic-class", "shop");
    }

    @Test
    void inheritanceInterfaces() throws IOException {
        check("02-inheritance-interfaces", "zoo");
    }

    @Test
    void generics() throws IOException {
        // java.util (stub, parent java) is a different Package from the analysed util: later slice
        check("03-generics", "util");
    }

    @Test
    void annotationsExceptions() throws IOException {
        check("04-annotations-exceptions", "app");
    }

    @Test
    void lambdasInnerClasses() throws IOException {
        check("05-lambdas-inner-classes", "ui");
    }
}
