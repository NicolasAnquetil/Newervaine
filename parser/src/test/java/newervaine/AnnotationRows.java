package newervaine;

import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstance;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstanceAttribute;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute;
import org.moosetechnology.model.famix.famixjavaentities.Comment;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixtraits.TSourceEntity;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: test helper. Describes the AnnotationInstances, their attributes and the Comments of a model as text
 * rows, so tests compare them with the N rows (annotation instances and attributes) of the worked examples.
 * Rows: {@code @Retry on <key>} (key of the annotated entity as in {@link MemberRows#key}; {@code Class Job} for a
 * type, {@code Package app}); {@code @Retry on <key> | times=3} for an attribute ({@code stub} after the type if the
 * annotation type is a stub, {@code stub-element} if the element is); {@code Comment on <key> | text of its anchor} (newlines
 * written {@code \n}). An anchor row is the row, then {@code file startPos-endPos encoding}.
 * Collaborators: {@link MemberRows}, {@link TypeRows}.
 * Main API: {@link #instances}, {@link #attributes}, {@link #comments}, {@link #anchorRows} (sorted lists,
 * duplicates kept).
 */
final class AnnotationRows {

    private AnnotationRows() {
    }

    static List<String> instances(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (AnnotationInstance each : model.repository().all(AnnotationInstance.class)) {
            rows.add(row(each));
        }
        Collections.sort(rows);
        return rows;
    }

    static List<String> attributes(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (AnnotationInstanceAttribute each : model.repository().all(AnnotationInstanceAttribute.class)) {
            rows.add(row(each));
        }
        Collections.sort(rows);
        return rows;
    }

    /** The comment rows; {@code root} is the project root, where the anchors' files are read for the text. */
    static List<String> comments(FamixModel model, Path root) throws IOException {
        List<String> rows = new ArrayList<>();
        for (Comment each : model.repository().all(Comment.class)) {
            rows.add(row(each, root));
        }
        Collections.sort(rows);
        return rows;
    }

    /** The anchors of the instances and attributes, each with its row. */
    static List<String> anchorRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        model.repository().all(AnnotationInstance.class).forEach(each -> rows.add(row(each) + anchor(each)));
        model.repository().all(AnnotationInstanceAttribute.class).forEach(each -> rows.add(row(each) + anchor(each)));
        Collections.sort(rows);
        return rows;
    }

    /** The anchors of the comments, each with its row. */
    static List<String> commentAnchorRows(FamixModel model, Path root) throws IOException {
        List<String> rows = new ArrayList<>();
        for (Comment each : model.repository().all(Comment.class)) {
            rows.add(row(each, root) + anchor(each));
        }
        Collections.sort(rows);
        return rows;
    }

    private static String anchor(TSourceEntity entity) {
        IndexedFileAnchor anchor = (IndexedFileAnchor) entity.getSourceAnchor();
        return " " + anchor.getFileName() + " " + anchor.getStartPos() + "-" + anchor.getEndPos() + " "
                + anchor.getEncoding();
    }

    private static String row(AnnotationInstance instance) {
        AnnotationType type = (AnnotationType) instance.getAnnotationType();
        return "@" + type.getName() + (Boolean.TRUE.equals(type.getIsStub()) ? "(stub)" : "") + " on "
                + key((NamedEntity) instance.getAnnotatedEntity());
    }

    private static String row(AnnotationInstanceAttribute attribute) {
        AnnotationTypeAttribute element = (AnnotationTypeAttribute) attribute.getAnnotationTypeAttribute();
        return row((AnnotationInstance) attribute.getParentAnnotationInstance()) + " | " + element.getName()
                + (Boolean.TRUE.equals(element.getIsStub()) ? "(stub)" : "") + "=" + attribute.getValue();
    }

    private static String row(Comment comment, Path root) throws IOException {
        return "Comment on " + key((NamedEntity) comment.getCommentedEntity()) + " | "
                + anchorText(comment, root).replace("\n", "\\n");
    }

    /** The text of the anchor of an entity: its UTF-8 bytes {@code startPos-endPos} (from 1, inclusive) of its file. */
    static String anchorText(TSourceEntity entity, Path root) throws IOException {
        IndexedFileAnchor anchor = (IndexedFileAnchor) entity.getSourceAnchor();
        byte[] bytes = Files.readAllBytes(root.resolve(anchor.getFileName()));
        return new String(bytes, anchor.getStartPos().intValue() - 1,
                anchor.getEndPos().intValue() - anchor.getStartPos().intValue() + 1,
                StandardCharsets.UTF_8);
    }

    private static String key(NamedEntity entity) {
        return switch (entity) {
            case Type type -> type.getClass().getSimpleName() + " " + type.getName();
            case Package aPackage -> "Package " + TypeRows.qualifiedName(aPackage);
            default -> MemberRows.key(entity);
        };
    }
}
