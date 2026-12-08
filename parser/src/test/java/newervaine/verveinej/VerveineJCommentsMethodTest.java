package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Enum;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.Comparator;
import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_CommentsMethod (#64), on resources/comments. The positions
 * are bytes (IndexedFileAnchor.md) where VerveineJ's are characters: ClassWithComments.java has one `é` (two bytes,
 * line 24, in a comment of the static block), so every position after it is VerveineJ's plus one (`afterAccent`).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJCommentsMethodTest {

    private final FamixModel model = parse("comments/ClassWithComments.java");

    /** A position of VerveineJ (in characters) past the `é` of the file, in bytes. */
    private static int afterAccent(int position) {
        return position + 1;
    }

    private static int startPos(TSourceEntity entity) {
        return ((IndexedFileAnchor) entity.getSourceAnchor()).getStartPos().intValue();
    }

    private static int endPos(TSourceEntity entity) {
        return ((IndexedFileAnchor) entity.getSourceAnchor()).getEndPos().intValue();
    }

    private List<Method> methodsWithAnchor() {
        return all(model, Method.class).stream().filter(m -> m.getSourceAnchor() != null)
                .sorted(Comparator.comparingInt(VerveineJCommentsMethodTest::startPos)).toList();
    }

    private static Comment firstComment(TWithComments entity) {
        return (Comment) entity.getComments().stream().min(Comparator.comparingInt(c -> startPos((Comment) c))).get();
    }

    @Test
    void testStartPosSourceAnchorMethod() {
        List<Method> methods = methodsWithAnchor();

        assertEquals(211, startPos(methods.get(0))); // <Initializer>
        assertEquals(afterAccent(473), startPos(methods.get(1))); // ClassWithComments()
        assertEquals(afterAccent(534), startPos(methods.get(2))); // ClassWithComments(int i)
        assertEquals(afterAccent(616), startPos(methods.get(3))); // ClassWithComments(int i, int j)
        assertEquals(afterAccent(760), startPos(methods.get(4))); // method1()
        assertEquals(afterAccent(833), startPos(methods.get(5))); // method2(int i)
        assertEquals(afterAccent(1015), startPos(methods.get(6))); // method3(int i, int j)
        assertEquals(afterAccent(1053), startPos(methods.get(7))); // method4()
        assertEquals(afterAccent(1135), startPos(methods.get(8))); // method5(double a)
        assertEquals(afterAccent(1242), startPos(methods.get(9))); // method6(double a, double b)
        assertEquals(afterAccent(1359), startPos(methods.get(10))); // methodWithoutBody(double a, double b, double c)
    }

    @Test
    void testEndPosSourceAnchorMethod() {
        List<Method> methods = methodsWithAnchor();
        assertEquals(11, methods.size());

        assertEquals(afterAccent(446), endPos(methods.get(0))); // <Initializer>
        assertEquals(afterAccent(498), endPos(methods.get(1))); // ClassWithComments()
        assertEquals(afterAccent(564), endPos(methods.get(2))); // ClassWithComments(int i)
        assertEquals(afterAccent(723), endPos(methods.get(3))); // ClassWithComments(int i, int j)
        assertEquals(afterAccent(779), endPos(methods.get(4))); // method1()
        assertEquals(afterAccent(945), endPos(methods.get(5))); // method2(int i)
        assertEquals(afterAccent(1046), endPos(methods.get(6))); // method3(int i, int j)
        assertEquals(afterAccent(1079), endPos(methods.get(7))); // method4()
        assertEquals(afterAccent(1169), endPos(methods.get(8))); // method5(double a)
        assertEquals(afterAccent(1286), endPos(methods.get(9))); // method6(double a, double b)
        assertEquals(afterAccent(1417), endPos(methods.get(10))); // methodWithoutBody(double a, double b, double c)
    }

    @Test
    void testSourceAnchorHasFile() {
        for (Method method : methodsWithAnchor()) {
            // VerveineJ's file name is the path it was given (`src/test/resources/comments/...`); here it is relative to
            // the project root (IndexedFileAnchor.md)
            assertEquals("comments/ClassWithComments.java", ((IndexedFileAnchor) method.getSourceAnchor()).getFileName());
        }
    }

    @Test
    void testAllComments() {
        assertEquals(16, all(model, Comment.class).size());
    }

    @Test
    void testInitializerComment() {
        Method mth = detect(model, Method.class, "<Initializer>");
        assertNotNull(mth);

        assertEquals(2, mth.getComments().size());
        assertEquals(246, startPos(firstComment(mth)));
        assertEquals(259, endPos(firstComment(mth)));
    }

    @Test
    void testBlockCommentBeforeMethod() {
        Method mth = detect(model, Method.class, "method1");
        assertNotNull(mth);

        // VerveineJ expected the block comment before method1 (730 to 754) on the method. A comment that is not a
        // Javadoc is on the innermost declaration that contains it, here the class (README, annotations and comments)
        assertEquals(0, mth.getComments().size());
        Comment comment = (Comment) detect(model, Class.class, "ClassWithComments").getComments().stream()
                .filter(c -> startPos((Comment) c) == 731).findFirst().get();
        assertEquals(755, endPos(comment));
    }

    @Test
    void testJavadocBeforeMethod() {
        Method mth = detect(model, Method.class, "method3");
        assertNotNull(mth);

        assertEquals(1, mth.getComments().size());
        assertEquals(afterAccent(952), startPos(firstComment(mth)));
        assertEquals(afterAccent(1009), endPos(firstComment(mth)));
    }

    @Test
    void testLineCommentBeforeMethod() {
        Method mth = detect(model, Method.class, "method5");
        assertNotNull(mth);

        // VerveineJ expected the line comment before method5 on the method; on the class here (README, annotations and
        // comments: a comment that is not a Javadoc is on the innermost declaration that contains it)
        assertEquals(0, mth.getComments().size());
        assertTrue(detect(model, Class.class, "ClassWithComments").getComments().stream()
                .anyMatch(c -> startPos((Comment) c) == afterAccent(1086) && endPos((Comment) c) == afterAccent(1129)));
    }

    @Test
    void testJavadocBeforeAttribute() {
        Attribute att = detect(model, Attribute.class, "x");
        assertNotNull(att);

        assertEquals(1, att.getComments().size());
        assertEquals(79, startPos(firstComment(att)));
        assertEquals(118, endPos(firstComment(att)));
    }

    @Test
    void testBlockCommentAttribute() {
        Attribute att = detect(model, Attribute.class, "y");
        assertNotNull(att);

        // VerveineJ expected the block comment before y (139 to 188) on the attribute; on the class here (README,
        // annotations and comments: a comment that is not a Javadoc is on the innermost declaration that contains it)
        assertEquals(0, att.getComments().size());
        assertTrue(detect(model, Class.class, "ClassWithComments").getComments().stream()
                .anyMatch(c -> startPos((Comment) c) == 139 && endPos((Comment) c) == 188));
    }

    @Test
    void testEmptyClassWithComment() {
        FamixModel inner = parse("comments/CommentInInnerClass.java");

        Class clazz = detect(inner, Class.class, "InnerClass");
        assertNotNull(clazz);

        assertEquals(2, clazz.getComments().size());

        Method mth = detect(inner, Method.class, "otherMethod");
        assertNotNull(mth);

        assertEquals(0, mth.getComments().size());
    }

    @Test
    void testAnnotationMemberContextIsPoppedBeforeNestedEnum() {
        FamixModel annotation = parse("comments/AnnotationWithNestedEnum.java");

        Enum nestedEnum = detect(annotation, Enum.class, "Feature");

        assertNotNull(nestedEnum, "Nested enum should be modeled");
        assertEquals(1, nestedEnum.getComments().size(), "Nested enum should receive its Javadoc comment");
    }

    @Test
    void testFieldInitializerLambdaLocalCommentIsPreservedWithoutAttributeComment() {
        FamixModel lambda = parse("comments/FieldInitializerLambdaLocal.java");

        Attribute task = detect(lambda, Attribute.class, "task");

        assertNotNull(task);
        assertEquals(1, all(lambda, Comment.class).size());
        // VerveineJ expected 0 comments on `task`. The comment is in the declaration of the attribute, the innermost
        // one that contains it (README, annotations and comments: only a local variable or a parameter holds none)
        assertEquals(1, task.getComments().size());
    }
}
