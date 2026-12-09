package newervaine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: a record and everything in it are not represented (decision on #19): no entity for the record, for the
 * types nested in it (class, interface, enum, annotation type, record, local and anonymous classes of its methods),
 * for their members, nor annotation, comment or association on them.
 * Collaborators: {@link TypeRows}, {@link MemberRows}, {@link AnnotationRows}, {@link AssociationRows}.
 */
class RecordRulesTest {

    @TempDir
    Path dir;

    @Test
    void aRecordAndEverythingInItHaveNoEntityAnnotationOrComment() throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                package p;
                @interface M { }
                class A { }
                /** doc */
                @M record R(@M int x) {
                    // in R
                    @M class N extends A {
                        /** in N */
                        @M int f = 1;
                        @M void m(@M int p) { /* in m */ int l = 0; Runnable r = new Runnable() { public void run() { } }; }
                    }
                    enum E { ONE }
                    interface I { }
                    @interface Q { int v(); }
                    record Inner(int y) { }
                    void k() { class Local { } }
                }
                """);
        var model = TypeRows.parse(dir);
        var names = TypeRows.typeRows(model).stream().filter(row -> !row.contains(" stub")).toList();
        assertEquals(List.of("AnnotationType M package | parentPackage=p annotationTypesContainer=Package:p",
                "Class A package | parentPackage=p typeContainer=Package:p"), names);
        assertEquals(List.of(), MemberRows.rows(model).stream().filter(row -> !row.contains(" stub")).toList());
        assertEquals(List.of(), AnnotationRows.instances(model));
        assertEquals(List.of(), AnnotationRows.comments(model, dir));
        assertTrue(AssociationRows.rows(model).stream().noneMatch(row -> row.contains("N") && !row.contains("Null")),
                AssociationRows.rows(model).toString());
    }
}
