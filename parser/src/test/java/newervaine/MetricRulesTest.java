package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the counting rules of the stored metrics (docs/metrics.md), each on a small program: what the lines of
 * code count, which entities hold the metric, what a branch and a statement are.
 * Collaborators: {@link MetricRows}, {@link TypeRows}.
 */
class MetricRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    @Test
    void linesCountBlankAndCommentLines() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {

                        // a comment
                        /* another
                           one */
                    }
                }
                """);
        assertEquals(List.of("Class A = 8", "Method A.m() = 6"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void aOneLineMethodHasOneLine() throws IOException {
        var model = parse("package p;\nclass A { void m() { } }\n");
        assertEquals(List.of("Class A = 1", "Method A.m() = 1"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void theLastLineCountsWithoutLineBreakAfterIt() throws IOException {
        var model = parse("package p;\nclass A {\n    void m() {\n    }\n}");
        assertEquals(List.of("Class A = 4", "Method A.m() = 2"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void windowsLineBreaksCountOnce() throws IOException {
        var model = parse("package p;\r\nclass A {\r\n    void m() {\r\n    }\r\n}\r\n");
        assertEquals(List.of("Class A = 4", "Method A.m() = 2"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void javadocIsOutsideTheAnchor() throws IOException {
        var model = parse("""
                package p;
                /**
                 * Doc.
                 */
                class A {
                    /** Doc. */
                    void m() { }
                }
                """);
        assertEquals(List.of("Class A = 4", "Method A.m() = 1"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void linesAreSetOnTypesAndMethodsWithAnAnchorOnly() throws IOException {
        var model = parse("""
                package p;
                interface I { void m(); }
                enum E {
                    X { void f() { } };
                    void f() { }
                }
                @interface N { int v(); }
                class A {
                    int x = 1;
                    static { }
                    { }
                    A() { }
                }
                """);
        assertEquals(Stream.of("Class A = 6", "Class _Anonymous(E) = 1", "Enum E = 4", "Interface I = 1",
                        "Method A.<Initializer>() = 1", "Method A.<Initializer>() = 1", "Method A.A() = 1",
                        "Method E.f() = 1", "Method I.m() = 1", "Method _Anonymous(E).f() = 1").sorted().toList(),
                rows(model, MetricRows.LINES));
    }

    private static List<String> rows(FamixModel model, java.util.function.Function<org.moosetechnology.model.famix.famixjavaentities.NamedEntity, Number> metric) {
        return MetricRows.rows(model, metric).stream().map(row -> row.replace("Initializer ", "Method ")).sorted().toList();
    }
}
