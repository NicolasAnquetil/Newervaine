package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.BodyDeclaration;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.Javadoc;
import org.eclipse.jdt.core.dom.NodeFinder;
import org.eclipse.jdt.core.dom.PackageDeclaration;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.moosetechnology.model.famix.famixjavaentities.Comment;
import org.moosetechnology.model.famix.famixtraits.TWithComments;

/**
 * Purpose: gives each comment of a compilation unit its {@link Comment} entity: {@code content} with the delimiters,
 * anchor on the comment's range, {@code commentedEntity}.
 * Collaborators: {@link DeclaredEntities} (the entity of a declaration), {@link SourceAnchors}, {@link FamixModel};
 * {@link ModelBuilder} runs it after the visitors that create the entities.
 * Invariants (the pages leave the attachment open: choices made here): a Javadoc is attached to the declaration it
 * documents (the first variable of a field declaration with several declarators; the package of a
 * {@code package-info.java}); any other comment (line, block, a Javadoc that documents nothing) to the innermost
 * declared entity whose declaration contains it (a type, anonymous class, method, initializer, attribute, enum
 * value, annotation type element, parameter or local variable, ranges as JDT gives them), else to the package of the
 * file (header, comments between types). A comment in a record, or documenting one, is dropped (no entity).
 * Main API: {@link #attach(CompilationUnit)}.
 */
final class CommentAttacher {

    private final FamixModel model;
    private final SourceAnchors anchors;
    private final DeclaredEntities entities;

    CommentAttacher(FamixModel model, SourceAnchors anchors, DeclaredEntities entities) {
        this.model = model;
        this.anchors = anchors;
        this.entities = entities;
    }

    void attach(CompilationUnit unit) {
        for (Object each : unit.getCommentList()) {
            org.eclipse.jdt.core.dom.Comment node = (org.eclipse.jdt.core.dom.Comment) each;
            TWithComments owner = ownerOf(node, unit);
            if (owner != null) { // designed: a comment of a record has no entity
                int end = node.getStartPosition() + node.getLength();
                Comment comment = new Comment();
                comment.setContent(anchors.textOf(node.getStartPosition(), end));
                comment.setSourceAnchor(anchors.ofRange(node.getStartPosition(), end));
                comment.setCommentedEntity(owner);
                model.repository().add(comment);
            }
        }
    }

    private TWithComments ownerOf(org.eclipse.jdt.core.dom.Comment comment, CompilationUnit unit) {
        if (comment instanceof Javadoc javadoc && javadoc.getParent() != null) {
            return documented(javadoc.getParent());
        }
        ASTNode node = new NodeFinder(unit, comment.getStartPosition(), comment.getLength()).getCoveringNode();
        for (; node != null; node = node.getParent()) {
            if (node instanceof RecordDeclaration) {
                return null;
            }
            if (entities.declaredBy(node) != null) {
                return (TWithComments) entities.declaredBy(node);
            }
        }
        return (TWithComments) fileEntity(unit);
    }

    private TWithComments documented(ASTNode declaration) {
        if (declaration instanceof RecordDeclaration) {
            return null;
        }
        if (declaration instanceof PackageDeclaration || declaration instanceof BodyDeclaration) {
            var documented = entities.annotatedBy(declaration);
            return documented.isEmpty() ? null : (TWithComments) documented.getFirst();
        }
        throw new IllegalStateException("Javadoc of " + declaration.getClass().getSimpleName());
    }

    private Object fileEntity(CompilationUnit unit) {
        PackageDeclaration declaration = unit.getPackage();
        return declaration == null ? model.defaultPackage() : model.packageNamed(declaration.getName().getFullyQualifiedName());
    }
}
