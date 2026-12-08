package newervaine.model;

import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnnotationTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.TypeDeclaration;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Type;

/**
 * Purpose: visits the type declarations of a compilation unit (classes, interfaces, enums, annotation
 * types, records, local classes, anonymous classes) and gives each declared type its source anchor.
 * Collaborators: {@link TypeResolver} creates the entity (name, kind, visibility, modifiers, containers);
 * {@link SourceAnchors} builds the anchor; {@link ModelBuilder} runs it on each unit.
 * Invariants: one anchor per declared type, from the first modifier or annotation (Javadoc excluded) to the
 * closing brace; for an anonymous class created by {@code new X() { ... }}, from {@code new} to the closing
 * brace; for the body of an enum constant, the whole constant (first annotation or name to the closing brace; a
 * choice made here, the docs do not cover it). A record (and everything inside it) gets no entity: one warning on stderr per record.
 * Each declared type also gets its numberOfLinesOfCode, the lines of its anchor, except an annotation type (the
 * worked example shows none).
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class TypeDeclarationVisitor extends ASTVisitor {

    private final TypeResolver types;
    private final SourceAnchors anchors;

    TypeDeclarationVisitor(TypeResolver types, SourceAnchors anchors) {
        this.types = types;
        this.anchors = anchors;
    }

    @Override
    public boolean visit(TypeDeclaration node) {
        return declared(node);
    }

    @Override
    public boolean visit(EnumDeclaration node) {
        return declared(node);
    }

    @Override
    public boolean visit(AnnotationTypeDeclaration node) {
        return declared(node);
    }

    /** No entity for a record, nor for its members: the metamodel has no Record (decision on #19). */
    @Override
    public boolean visit(RecordDeclaration node) {
        int line = ((CompilationUnit) node.getRoot()).getLineNumber(node.getStartPosition());
        System.err.println(anchors.fileName() + ":" + line + ": record " + node.getName().getIdentifier()
                + " is not represented (out of scope until Record is added to Famix)");
        return false;
    }

    /** Invalid source: a method JDT gives no binding is skipped with its body (reported by {@link MemberDeclarationVisitor}). */
    @Override
    public boolean visit(org.eclipse.jdt.core.dom.MethodDeclaration node) {
        return node.resolveBinding() != null;
    }

    @Override
    public boolean visit(AnonymousClassDeclaration node) {
        Type type = types.entityOf(node.resolveBinding());
        IndexedFileAnchor anchor;
        if (node.getParent() instanceof EnumConstantDeclaration constant) {
            // choice made here (docs do not cover it): the whole constant, from its first annotation or its name
            anchor = anchors.ofDeclaration(constant);
        } else {
            anchor = anchors.ofNode(node.getParent());
        }
        type.setSourceAnchor(anchor);
        type.setNumberOfLinesOfCode(anchors.lineCount(anchor));
        return true;
    }

    private boolean declared(AbstractTypeDeclaration node) {
        Type type = types.entityOf(node.resolveBinding());
        IndexedFileAnchor anchor = anchors.ofDeclaration(node);
        type.setSourceAnchor(anchor);
        if (!(node instanceof AnnotationTypeDeclaration)) { // the example shows none on an annotation type
            type.setNumberOfLinesOfCode(anchors.lineCount(anchor));
        }
        return true;
    }
}
