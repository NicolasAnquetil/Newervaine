package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the AnnotationInstance and AnnotationInstanceAttribute rows (N rows) and the Comment rows of the five
 * worked examples (docs/examples), with their anchors: only example 4 has an annotation, none has a comment.
 * Collaborators: {@link AnnotationRows}.
 */
class ExampleAnnotationsTest {

    @Test
    void annotationsExceptionsHasTheRetryInstanceAndItsAttribute() throws IOException {
        var model = TypeRows.parse(ExamplePackages.example("04-annotations-exceptions"));
        assertEquals(List.of("@Retry on Method Job.run()"), AnnotationRows.instances(model));
        assertEquals(List.of("@Retry on Method Job.run() | times=3"), AnnotationRows.attributes(model));
        assertEquals(List.of(), AnnotationRows.comments(model, ExamplePackages.example("04-annotations-exceptions")));
        // S9: the whole annotation, S10: the element-value pair
        assertEquals(List.of(
                "@Retry on Method Job.run() app/Job.java 38-54 UTF-8",
                "@Retry on Method Job.run() | times=3 app/Job.java 45-53 UTF-8"), AnnotationRows.anchorRows(model));
    }

    @Test
    void theOtherExamplesHaveNeitherAnnotationNorComment() throws IOException {
        for (String example : List.of("01-basic-class", "02-inheritance-interfaces", "03-generics",
                "05-lambdas-inner-classes")) {
            var model = TypeRows.parse(ExamplePackages.example(example));
            assertEquals(List.of(), AnnotationRows.anchorRows(model), example);
            assertEquals(List.of(), AnnotationRows.commentAnchorRows(model, ExamplePackages.example(example)), example);
        }
    }
}
