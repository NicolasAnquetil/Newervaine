package newervaine.frontend;

import newervaine.ExamplePackagesAccess;
import newervaine.Options;
import newervaine.model.FamixModel;
import org.eclipse.jdt.core.JavaCore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.moosetechnology.model.famix.famixjavaentities.Package;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the JDT front end: the Java level reaches the compiler options, a JDT error is reported on stderr
 * without stopping the run, module-info.java does not create the default package.
 * Collaborators: {@link SourceParser}, {@link FamixModel}.
 */
class SourceParserTest {

    @TempDir
    Path dir;

    private FamixModel parse() throws IOException {
        FamixModel model = new FamixModel();
        new SourceParser(new Options(List.of(dir), List.of(), "21", "json", dir.resolve("unused"), dir)).parseInto(model);
        return model;
    }

    @Test
    void javaLevelReachesCompilerOptions() {
        Map<String, String> options = SourceParser.compilerOptions("17");
        assertEquals("17", options.get(JavaCore.COMPILER_SOURCE));
        assertEquals("17", options.get(JavaCore.COMPILER_COMPLIANCE));
        assertEquals("17", options.get(JavaCore.COMPILER_CODEGEN_TARGET_PLATFORM));
    }

    @Test
    void jdtErrorIsReportedAndParsingContinues() throws IOException {
        Files.writeString(dir.resolve("Bad.java"), "package bad; class Bad { int x = ; }");
        Files.writeString(dir.resolve("Good.java"), "package good; class Good { }");
        PrintStream saved = System.err;
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        FamixModel model;
        try {
            System.setErr(new PrintStream(err));
            model = parse();
        } finally {
            System.setErr(saved);
        }
        assertTrue(err.toString().contains("Bad.java"), err.toString());
        assertEquals(Map.of("bad", false, "good", false, "java", true, "java.lang", true), ExamplePackagesAccess.packagesOf(model));
    }

    @Test
    void moduleInfoCreatesNoPackage() throws IOException {
        Files.writeString(dir.resolve("module-info.java"), "module m { }");
        Files.writeString(dir.resolve("P.java"), "package p; class P { }");
        FamixModel model = parse();
        assertEquals(Map.of("p", false, "java", true, "java.lang", true), ExamplePackagesAccess.packagesOf(model));
        assertEquals(3, model.repository().all(Package.class).size());
    }
}
