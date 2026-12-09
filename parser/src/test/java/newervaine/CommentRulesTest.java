package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Purpose: the comment rules (docs/entities/Comment.md, TComment, TWithComments), each on a small program: the text
 * of the anchor with its delimiters, no content, Javadoc attached to the declaration it documents, other comments to the innermost declared
 * entity containing them (else the package), the Javadoc of a field with several declarators, a Javadoc that
 * documents nothing, a comment of a record, the comment of a {@code package-info.java}, anchors in bytes with
 * non-ASCII text. The pages leave the attachment open: the choices are in {@code parser/README.md}.
 * Collaborators: {@link AnnotationRows}, {@link TypeRows}.
 */
class CommentRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        return parseFile("p/A.java", source);
    }

    private FamixModel parseFile(String name, String source) throws IOException {
        Path file = dir.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    /** The anchor row of the comment {@code text}: {@code start-end} in UTF-8 bytes from 1, end inclusive. */
    private static String anchored(String row, String source, String text) {
        int start = source.indexOf(text);
        int bytesBefore = source.substring(0, start).getBytes(StandardCharsets.UTF_8).length;
        int length = text.getBytes(StandardCharsets.UTF_8).length;
        return row + " p/A.java " + (bytesBefore + 1) + "-" + (bytesBefore + length) + " UTF-8";
    }

    @Test
    void theTextOfACommentIsItsAnchorTextWithItsDelimitersAndItHasNoContent() throws IOException {
        String source = """
                package p;
                class A {
                    // line
                    /* block */
                    /** javadoc */
                    void m() { }
                    /* two
                       lines */
                }
                """;
        var model = parse(source);
        // a comment that directly precedes a declaration is on it, like a Javadoc; the one before `}` is on the class
        assertEquals(List.of(
                "Comment on Class A | /* two\\n       lines */",
                "Comment on Method A.m() | /* block */",
                "Comment on Method A.m() | /** javadoc */",
                "Comment on Method A.m() | // line"), AnnotationRows.comments(model, dir));
        assertEquals(List.of(
                anchored("Comment on Class A | /* two\\n       lines */", source, "/* two\n       lines */"),
                anchored("Comment on Method A.m() | /* block */", source, "/* block */"),
                anchored("Comment on Method A.m() | /** javadoc */", source, "/** javadoc */"),
                anchored("Comment on Method A.m() | // line", source, "// line")),
                AnnotationRows.commentAnchorRows(model, dir));
        // Moose 14 has no content: the text is the anchor's (#68)
        for (var comment : model.repository().all(org.moosetechnology.model.famix.famixjavaentities.Comment.class)) {
            assertNull(comment.getContent());
        }
    }

    @Test
    void aJavadocIsAttachedToTheDeclarationItDocuments() throws IOException {
        String source = """
                package p;
                /** type */
                @Deprecated
                public class A {
                    /** field */
                    int a, b;
                    /** constructor */
                    A() { }
                    /** init */
                    { }
                    /** nested */
                    enum E {
                        /** value */
                        ONE
                    }
                    /** element */
                    @interface Q { /** member */ int v(); }
                }
                """;
        var model = parse(source);
        assertEquals(List.of(
                "Comment on AnnotationType Q | /** element */",
                "Comment on AnnotationTypeAttribute Q.v | /** member */",
                "Comment on Attribute A.a | /** field */",
                "Comment on Class A | /** type */",
                "Comment on Enum E | /** nested */",
                "Comment on EnumValue E.ONE | /** value */",
                "Comment on Initializer A.<Initializer>() | /** init */",
                "Comment on Method A.A() | /** constructor */"), AnnotationRows.comments(model, dir));
    }

    @Test
    void otherCommentsGoToTheInnermostDeclaredEntityContainingThem() throws IOException {
        String source = """
                // header
                package p;
                // between
                class A {
                    int f = 1; // trailing field
                    void m(int p /* after p */) {
                        // body
                        Runnable r = new Runnable() {
                            // in anonymous
                            public void run() { /* in run */ }
                        };
                        int x /* before init */ = 1; // trailing x
                    }
                    static { /* in block */ }
                }
                // footer
                """;
        var model = parse(source);
        assertEquals(List.of(
                "Comment on Class A | // trailing field",
                "Comment on Method _Anonymous(Runnable).run() | // in anonymous",
                "Comment on Initializer A.<Initializer>() | /* in block */",
                "Comment on Method A.m(int) | /* before init */",
                "Comment on Method A.m(int) | // body",
                "Comment on Method A.m(int) | // trailing x",
                "Comment on Method A.m(int) | /* after p */",
                "Comment on Method _Anonymous(Runnable).run() | /* in run */",
                "Comment on Class A | // between",
                "Comment on Package p | // footer",
                "Comment on Package p | // header").stream().sorted().toList(), AnnotationRows.comments(model, dir));
    }

    @Test
    void aCommentThatDirectlyPrecedesADeclarationIsOnItATrailingCommentIsNot() throws IOException {
        String source = """
                package p;
                class A {
                    int a; // trailing a
                    int b;
                    // lead of c
                    /* second lead */
                    @Deprecated
                    int c;
                    void m() { // body
                        int x;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(List.of(
                "Comment on Attribute A.c | /* second lead */",
                "Comment on Attribute A.c | // lead of c",
                "Comment on Class A | // trailing a",
                "Comment on Method A.m() | // body"), AnnotationRows.comments(model, dir));
    }

    @Test
    void aCommentInALambdaOrAParameterIsOnTheMethodNotTheVariable() throws IOException {
        String source = """
                package p;
                class A {
                    void m(int /* in param */ p) {
                        Runnable r = () -> {
                            // in lambda
                        };
                    }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("Comment on Method A.m(int) | /* in param */", "Comment on Method A.m(int) | // in lambda"),
                AnnotationRows.comments(model, dir));
    }

    @Test
    void aCommentBetweenTheDeclaratorsOfAFieldIsOnTheFirstDeclarator() throws IOException {
        String source = """
                package p;
                class A {
                    int a = 0 /* mid */, /* x */ b = 2; // after
                    int /* type */ c;
                }
                """;
        var model = parse(source);
        assertEquals(List.of("Comment on Attribute A.a | /* mid */", "Comment on Attribute A.a | /* x */",
                "Comment on Attribute A.c | /* type */", "Comment on Class A | // after"),
                AnnotationRows.comments(model, dir));
    }

    @Test
    void aJavadocOfSeveralDeclaratorsIsOnTheFirstAndAnOrphanJavadocIsAnyComment() throws IOException {
        String source = """
                package p;
                class A {
                    /** both */
                    int a, b;
                    void m() {
                        /** orphan */
                        int x;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("Comment on Attribute A.a | /** both */", "Comment on Method A.m() | /** orphan */"),
                AnnotationRows.comments(model, dir));
    }

    @Test
    void theCommentsOfARecordAreDropped() throws IOException {
        String source = """
                package p;
                /** doc of the record */
                record R(int a) {
                    // in the record
                    void m() { /* in m */ }
                }
                // after the record
                class A { }
                """;
        var model = parse(source);
        assertEquals(List.of("Comment on Class A | // after the record"), AnnotationRows.comments(model, dir));
    }

    @Test
    void thePackageInfoJavadocIsOnThePackage() throws IOException {
        parseFile("p/A.java", "package p;\nclass A { }\n");
        var model = parseFile("p/package-info.java", "/** The package. */\n@Deprecated\npackage p;\n");
        assertEquals(List.of("Comment on Package p | /** The package. */"), AnnotationRows.comments(model, dir));
    }

    @Test
    void anchorsCountBytesWithNonAsciiText() throws IOException {
        String source = """
                package p;
                class A {
                    String s = "é€"; /* é€ */
                    // naïve 😀
                }
                """;
        var model = parse(source);
        assertEquals(List.of(
                anchored("Comment on Class A | /* é€ */", source, "/* é€ */"),
                anchored("Comment on Class A | // naïve 😀", source, "// naïve 😀")).stream().sorted().toList(),
                AnnotationRows.commentAnchorRows(model, dir));
    }
}
