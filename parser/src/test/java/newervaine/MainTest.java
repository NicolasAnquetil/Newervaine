package newervaine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: command line handling: defaults, repeated and path-separated options, each usage error, the exit
 * status, and one end-to-end run through {@link Main#run} writing JSON and MSE files.
 * Collaborators: {@link Main}, {@link Options}.
 */
class MainTest {

    @TempDir
    Path dir;

    private String[] args(String... more) throws IOException {
        Files.createDirectories(dir.resolve("src"));
        String[] base = {"--source", dir.resolve("src").toString(), "--output", dir.resolve("out").toString(),
                "--root", dir.toString()};
        String[] all = new String[base.length + more.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(more, 0, all, base.length, more.length);
        return all;
    }

    private void assertUsageError(String expected, String... args) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Main.parseArguments(args));
        assertTrue(e.getMessage().contains(expected), e.getMessage());
        assertTrue(e.getMessage().contains("usage:"), e.getMessage());
    }

    @Test
    void defaults() throws IOException {
        Options o = Main.parseArguments(args());
        assertEquals("21", o.javaLevel());
        assertEquals("json", o.format());
        assertEquals(List.of(), o.classpath());
        assertEquals(List.of(dir.resolve("src")), o.sourceDirs());
        assertEquals(dir.resolve("out"), o.output());
        assertEquals(dir, o.root());
        assertTrue(o.anchorsAssociations());
    }

    @Test
    void anchorSetting() throws IOException {
        assertFalse(Main.parseArguments(args("--anchor", "entity")).anchorsAssociations());
        assertTrue(Main.parseArguments(args("--anchor", "assoc")).anchorsAssociations());
    }

    @Test
    void rootDefaultsToTheCurrentDirectory() throws IOException {
        Path cwd = Path.of("").toAbsolutePath();
        Options o = Main.parseArguments(new String[] {"--source", ".", "--output", "o"});
        assertEquals(cwd, o.root());
    }

    @Test
    void sourceOutsideTheRootIsAUsageError() throws IOException {
        Files.createDirectories(dir.resolve("src"));
        assertUsageError("not under the root", "--source", dir.resolve("src").toString(), "--output", "o",
                "--root", dir.resolve("elsewhere").toString());
    }

    @Test
    void repeatedSourceAndClasspathSplitting() throws IOException {
        Files.createDirectories(dir.resolve("other"));
        String cp = "a.jar" + File.pathSeparator + "lib" + File.pathSeparator + File.pathSeparator + "b.jar";
        Options o = Main.parseArguments(args("--source", dir.resolve("other").toString(),
                "--classpath", cp, "--java", "17", "--format", "mse"));
        assertEquals(List.of(dir.resolve("src"), dir.resolve("other")), o.sourceDirs());
        assertEquals(List.of("a.jar", "lib", "b.jar"), o.classpath());
        assertEquals("17", o.javaLevel());
        assertEquals("mse", o.format());
    }

    @Test
    void usageErrors() throws IOException {
        assertUsageError("unknown option --bogus", args("--bogus", "x"));
        assertUsageError("missing value for --format", args("--format"));
        assertUsageError("unknown Java level 99", args("--java", "99"));
        assertUsageError("unknown anchor setting none", args("--anchor", "none"));
        assertUsageError("source directory not found", "--source", dir.resolve("nope").toString(), "--output", "o");
        assertUsageError("at least one --source", "--output", "o");
        assertUsageError("--output is required", "--source", dir.toString(), "--root", dir.toString());
    }

    @Test
    void usageErrorGivesStatus2WithoutStackTraceAndNoOutput() throws IOException {
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        assertEquals(2, Main.run(args("--format", "xml"), new PrintStream(err)));
        assertTrue(err.toString().contains("unknown format xml"));
        assertFalse(err.toString().contains("\tat "));
        assertFalse(Files.exists(dir.resolve("out")));
    }

    @Test
    void endToEndWritesJsonAndMse() throws IOException {
        Path example = Path.of("src/test/resources/examples/01-basic-class");
        for (String format : new String[] {"json", "mse"}) {
            Path out = dir.resolve("model." + format);
            ByteArrayOutputStream err = new ByteArrayOutputStream();
            assertEquals(0, Main.run(new String[] {"--source", example.toString(), "--format", format,
                    "--output", out.toString()}, new PrintStream(err)));
            assertEquals("", err.toString());
            assertTrue(Files.readString(out).contains("Famix-Java-Entities.Package"));
            assertTrue(Files.readString(out).contains("shop"));
        }
    }
}
