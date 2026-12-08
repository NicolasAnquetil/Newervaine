package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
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
    void aLoneCarriageReturnIsALineBreak() throws IOException {
        var model = parse("package p;\rclass A {\r    void m() {\r    }\r}\r");
        assertEquals(List.of("Class A = 4", "Method A.m() = 2"), MetricRows.rows(model, MetricRows.LINES));
    }

    @Test
    void anEnumHasLines() throws IOException {
        var model = parse("package p;\nenum E {\n    X, Y\n}\n");
        assertEquals(List.of("Enum E = 3"), MetricRows.rows(model, MetricRows.LINES));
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

    private static List<String> rows(FamixModel model, Function<NamedEntity, Number> metric) {
        return MetricRows.rows(model, metric).stream().map(row -> row.replace("Initializer ", "Method ")).sorted().toList();
    }

    private static final String M = "Method A.m()";

    /** The complexity and the statements of {@code m}, whose body is given, in a class A. */
    private String metrics(String body) throws IOException {
        return metricsOf(parse("package p;\nclass A {\n    int x;\n    void m() {\n" + body + "\n    }\n}\n"), M);
    }

    private static String metricsOf(FamixModel model, String key) {
        return "cc=" + value(model, MetricRows.COMPLEXITY, key) + " st=" + value(model, MetricRows.STATEMENTS, key);
    }

    private static int value(FamixModel model, Function<NamedEntity, Number> metric, String key) {
        String prefix = key + " = ";
        return MetricRows.rows(model, metric).stream().filter(row -> row.startsWith(prefix))
                .map(row -> Integer.parseInt(row.substring(prefix.length()))).findFirst().orElseThrow();
    }

    @Test
    void anEmptyMethodHasComplexityOneAndNoStatement() throws IOException {
        assertEquals("cc=1 st=0", metrics(""));
    }

    @Test
    void anIfAddsOneBranch() throws IOException {
        assertEquals("cc=2 st=2", metrics("if (x > 0) { x = 1; }"));
    }

    @Test
    void aForAddsOneBranch() throws IOException {
        assertEquals("cc=2 st=2", metrics("for (int i = 0; i < 3; i++) { x++; }"));
    }

    @Test
    void anEnhancedForAddsOneBranch() throws IOException {
        assertEquals("cc=2 st=2", metrics("for (int i : new int[0]) { x++; }"));
    }

    @Test
    void aWhileAddsOneBranch() throws IOException {
        assertEquals("cc=2 st=2", metrics("while (x < 3) { x++; }"));
    }

    @Test
    void aDoWhileAddsOneBranch() throws IOException {
        assertEquals("cc=2 st=2", metrics("do { x++; } while (x < 3);"));
    }

    @Test
    void eachCatchAddsOneBranchAndTheTryAddsNone() throws IOException {
        assertEquals("cc=2 st=3", metrics("try { x++; } catch (RuntimeException e) { x--; }"));
        assertEquals("cc=3 st=3", metrics("try { x++; } catch (RuntimeException e) { x--; } catch (Error e) { }"));
    }

    @Test
    void anElseIfIsAnotherBranchAndAnElseNone() throws IOException {
        assertEquals("cc=3 st=5", metrics("if (x > 0) x = 1; else if (x < 0) x = 2; else x = 3;"));
    }

    @Test
    void eachTernaryAddsOneBranch() throws IOException {
        assertEquals("cc=3 st=1", metrics("x = x > 0 ? (x > 1 ? 2 : 1) : 0;"));
    }

    @Test
    void booleanOperatorsAddNothing() throws IOException {
        assertEquals("cc=1 st=1", metrics("boolean b = x > 0 && x < 3 || x == 7;"));
    }

    @Test
    void eachCaseOfASwitchStatementAddsOneBranchButNotTheDefault() throws IOException {
        assertEquals("cc=3 st=6",
                metrics("switch (x) { case 1: x = 1; break; case 2: x = 2; break; default: x = 0; }"));
    }

    @Test
    void fallThroughLabelsAddOneBranchEach() throws IOException {
        assertEquals("cc=4 st=2", metrics("switch (x) { case 1: case 2: case 3: x = 1; default: }"));
    }

    @Test
    void aSwitchRuleWithSeveralLabelsAddsOneBranchAndItsExpressionBodyIsAStatement() throws IOException {
        assertEquals("cc=3 st=4",
                metrics("switch (x) { case 1, 2 -> x = 1; case 3 -> x = 2; default -> x = 0; }"));
    }

    @Test
    void aSwitchExpressionAddsItsCasesAndEachYieldIsAStatement() throws IOException {
        assertEquals("cc=3 st=4", metrics("int y = switch (x) { case 1 -> 1; case 2 -> { yield 2; } default -> 0; };"));
    }

    @Test
    void aBlockIsNotAStatementButItsContentIs() throws IOException {
        assertEquals("cc=1 st=2", metrics("{ x = 1; { x = 2; } }"));
    }

    @Test
    void theNestedStatementsOfATryAreAllCounted() throws IOException {
        assertEquals("cc=2 st=5", metrics("try { x = 1; if (x > 0) { x = 2; } } finally { x = 3; }"));
    }

    @Test
    void aLocalClassDeclarationIsOneStatementAndItsMethodsCountForThemselves() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {
                        class L {
                            int f(int y) { if (y > 0) { return 1; } return 0; }
                        }
                        new L();
                    }
                }
                """);
        assertEquals("cc=1 st=2", metricsOf(model, M));
        assertEquals("cc=2 st=3", metricsOf(model, "Method L.f(int)"));
    }

    @Test
    void aLambdaBodyIsNotCountedInTheEnclosingMethod() throws IOException {
        assertEquals("cc=1 st=1", metrics("Runnable r = () -> { if (x > 0) { x = 1; } while (x > 1) { x--; } };"));
        assertEquals("cc=1 st=1", metrics("java.util.function.IntSupplier s = () -> x > 0 ? 1 : 2;"));
    }

    @Test
    void anAnonymousClassBodyIsNotCountedInTheEnclosingMethodButInItsOwnMethods() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {
                        Runnable r = new Runnable() {
                            public void run() { if (hashCode() > 0) { return; } hashCode(); }
                        };
                    }
                }
                """);
        assertEquals("cc=1 st=1", metricsOf(model, M));
        assertEquals("cc=2 st=3", metricsOf(model, "Method _Anonymous(Runnable).run()"));
    }

    @Test
    void aLabeledStatementAndTheStatementItLabelsAreTwoStatements() throws IOException {
        assertEquals("cc=2 st=3", metrics("outer: while (x < 3) { x++; }"));
    }

    @Test
    void anEmptyStatementIsAStatement() throws IOException {
        assertEquals("cc=1 st=1", metrics(";"));
    }

    @Test
    void anAbstractMethodHasComplexityOneAndNoStatement() throws IOException {
        var model = parse("package p;\nabstract class A { abstract void m(); }\n");
        assertEquals("cc=1 st=0", metricsOf(model, M));
    }

    @Test
    void anInitializationBlockHasTheMetricsOfItsCodeButTheFieldInitializersNone() throws IOException {
        var model = parse("""
                package p;
                class A {
                    int x;
                    { if (x > 0) { x = 1; } x = 2; }
                    int y = x > 0 ? 1 : 2;
                    Runnable r = () -> { if (x > 0) { x = 3; } };
                }
                """);
        assertEquals(List.of("Initializer A.<Initializer>() = 2"), MetricRows.rows(model, MetricRows.COMPLEXITY));
        assertEquals(List.of("Initializer A.<Initializer>() = 3"), MetricRows.rows(model, MetricRows.STATEMENTS));
    }

    @Test
    void whatAnEnumConstantHoldsIsNotCountedInAMethod() throws IOException {
        var model = parse("package p;\nenum E { X { void f() { if (true) { } } }; void g() { } }\n");
        assertEquals(List.of("Method E.g() = 1", "Method _Anonymous(E).f() = 2"),
                MetricRows.rows(model, MetricRows.COMPLEXITY));
    }
}
