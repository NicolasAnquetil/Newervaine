package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.BodyDeclaration;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.Javadoc;
import org.eclipse.jdt.core.dom.NodeFinder;
import org.eclipse.jdt.core.dom.PackageDeclaration;
import org.moosetechnology.model.famix.famixjavaentities.Comment;
import org.moosetechnology.model.famix.famixjavaentities.LocalVariable;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixjavaentities.Parameter;
import org.moosetechnology.model.famix.famixtraits.TWithComments;

/**
 * Purpose: gives each comment of a compilation unit its {@link Comment} entity: {@code content} with the delimiters,
 * anchor on the comment's range, {@code commentedEntity}.
 * Collaborators: {@link DeclaredEntities} (the entity of a declaration), {@link SourceAnchors}, {@link FamixModel};
 * {@link ModelBuilder} runs it after the visitors that create the entities.
 * Invariants (the pages leave the attachment open: choices made here): a Javadoc is attached to the declaration it
 * documents (the first variable of a field declaration with several declarators; the package of a
 * {@code package-info.java}); any other comment (line, block, a Javadoc that documents nothing) that directly precedes a
 * declaration (only whitespace or comments between, no code before it on its own line) to that declaration, like a
 * Javadoc; the others to the innermost
 * declared type (anonymous classes too), method (initializers too), attribute, enum value or annotation type element
 * whose declaration contains it (ranges as JDT gives them; a comment between the declarators of a field, or between its
 * type and a name, is on the first declarator); never a parameter or a local variable, so a comment in a
 * lambda that initializes a local is on the method; else to the package of the
 * file (header, footer). A comment in a record, or documenting one, is dropped (no entity).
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
        ASTNode following = declarationAfter(comment, unit);
        if (following != null) {
            return documented(following);
        }
        ASTNode node = new NodeFinder(unit, comment.getStartPosition(), comment.getLength()).getCoveringNode();
        if (DeclaredEntities.inRecord(node)) {
            return null;
        }
        for (; node != null; node = node.getParent()) {
            // between the declarators of a field (or between its type and its name): the first declarator
            NamedEntity declared = node instanceof FieldDeclaration field
                    ? entities.annotatedBy(field).getFirst()
                    : entities.declaredBy(node);
            if (declared != null && !(declared instanceof Parameter || declared instanceof LocalVariable)) {
                return (TWithComments) declared;
            }
        }
        return (TWithComments) fileEntity(unit);
    }

    /**
     * The declaration that the comment directly precedes: only whitespace or other comments between them, no code, and
     * no code before the comment on its line (a trailing comment belongs to what precedes it). Null if there is none.
     */
    private ASTNode declarationAfter(org.eclipse.jdt.core.dom.Comment comment, CompilationUnit unit) {
        int length = anchors.textLength();
        int start = comment.getStartPosition();
        int lineStart = anchors.textOf(0, start).lastIndexOf('\n') + 1;
        if (!anchors.textOf(lineStart, start).isBlank()) {
            return null;
        }
        int next = start + comment.getLength();
        while (next < length) {
            if (Character.isWhitespace(anchors.textOf(next, next + 1).charAt(0))) {
                next++;
            } else if (anchors.textOf(next, Math.min(next + 2, length)).equals("//")) {
                next = lineEnd(next, length);
            } else if (anchors.textOf(next, Math.min(next + 2, length)).equals("/*")) {
                next = blockEnd(next, length);
            } else {
                break;
            }
        }
        if (next >= length) {
            return null;
        }
        for (ASTNode node = new NodeFinder(unit, next, 1).getCoveringNode(); node != null; node = node.getParent()) {
            if (node instanceof BodyDeclaration) {
                return node.getStartPosition() >= start + comment.getLength() ? node : null;
            }
        }
        return null;
    }

    private int lineEnd(int from, int length) {
        int end = from;
        while (end < length && anchors.textOf(end, end + 1).charAt(0) != '\n') {
            end++;
        }
        return end;
    }

    private int blockEnd(int from, int length) {
        int end = from + 2;
        while (end + 1 < length && !anchors.textOf(end, end + 2).equals("*/")) {
            end++;
        }
        return end + 2;
    }

    private TWithComments documented(ASTNode declaration) {
        if (DeclaredEntities.inRecord(declaration)) {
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
