package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Purpose: package nesting and the unnamed package, which the worked examples do not exercise on analysed
 * code: {@code a.b.c} gives three nested Packages (one entity each, shared by several files), a file without
 * package declaration gives the Package named {@code <default-package>}.
 * Collaborators: {@link ExamplePackages}.
 */
class PackageNestingTest {

    @TempDir
    Path dir;

    @Test
    void dottedNamesAreNestedAndShared() throws IOException {
        Files.createDirectories(dir.resolve("a/b/c"));
        Files.writeString(dir.resolve("a/b/c/X.java"), "package a.b.c; class X { }");
        Files.writeString(dir.resolve("a/b/c/Y.java"), "package a.b.c; class Y { }");
        Files.writeString(dir.resolve("Z.java"), "class Z { }");
        FamixModel model = ExamplePackages.parse(dir);

        // java and java.lang: stub packages of Object, the implicit superclass
        assertEquals(Map.of("a", false, "a.b", false, "a.b.c", false, "<default-package>", false,
                        "java", true, "java.lang", true),
                ExamplePackages.packagesOf(model));
        assertSame(model.packageNamed("a.b"), model.packageNamed("a.b.c").getParentPackage());
        assertNull(model.packageNamed("a").getParentPackage());
        assertNull(model.defaultPackage().getParentPackage());
    }
}
