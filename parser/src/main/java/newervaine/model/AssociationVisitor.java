package newervaine.model;

import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.TypeDeclaration;
import org.moosetechnology.model.famix.famixjavaentities.Type;

/**
 * Purpose: visits a compilation unit and creates the structural associations of its declarations: Inheritance and
 * Implementation of the types (and of the anonymous classes), EntityTyping, Import, and the exceptions of methods.
 * It extends {@link MemberDeclarationVisitor}, which creates the declared members and variables and keeps the
 * current behaviour, and replaces it in {@link ModelBuilder} (one pass).
 * Collaborators: {@link Associations} creates the associations; {@link TypeResolver} and {@link MemberResolver}
 * give the entities.
 * Invariants: every {@code visit} override calls {@code super.visit(node)} first, so the entity of the node and the
 * current behaviour exist. A record is skipped (no entity).
 * Main API: used as an {@link org.eclipse.jdt.core.dom.ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class AssociationVisitor extends MemberDeclarationVisitor {

    private final TypeResolver types;
    private final SourceAnchors anchors;
    private final Associations associations;

    AssociationVisitor(TypeResolver types, MemberResolver members, SourceAnchors anchors,
            Associations associations) {
        super(types, members, anchors);
        this.types = types;
        this.anchors = anchors;
        this.associations = associations;
    }

    /**
     * A class: Inheritance to the written superclass, or to {@code Object}; Implementation of each interface. An
     * interface: one Inheritance per super-interface, no implicit one.
     */
    @Override
    public boolean visit(TypeDeclaration node) {
        Type type = types.entityOf(node.resolveBinding());
        if (node.isInterface()) {
            node.superInterfaceTypes().forEach(each ->
                    associations.inheritance(type, (org.eclipse.jdt.core.dom.Type) each, anchors));
        } else {
            if (node.getSuperclassType() != null) {
                associations.inheritance(type, node.getSuperclassType(), anchors);
            } else {
                implicitSuperclass(type, node.resolveBinding());
            }
            node.superInterfaceTypes().forEach(each ->
                    associations.implementation(type, (org.eclipse.jdt.core.dom.Type) each, anchors));
        }
        return true;
    }

    /**
     * An enum: Inheritance to {@code java.lang.Enum}, no anchor. Its {@code implements} clause gives nothing: an
     * Enum has no end for an Implementation (docs/entities/Enum.md).
     */
    @Override
    public boolean visit(EnumDeclaration node) {
        implicitSuperclass(types.entityOf(node.resolveBinding()), node.resolveBinding());
        return true;
    }

    /**
     * {@code new C() { }}: Inheritance to C; {@code new I() { }}: Implementation to I and the implicit Inheritance
     * to {@code Object}. The body of an enum constant extends its enum: Inheritance with no anchor (nothing is
     * written).
     */
    @Override
    public boolean visit(AnonymousClassDeclaration node) {
        super.visit(node);
        Type type = types.entityOf(node.resolveBinding());
        if (node.getParent() instanceof ClassInstanceCreation creation) {
            org.eclipse.jdt.core.dom.Type written = creation.getType();
            if (written.resolveBinding().isInterface()) {
                associations.implementation(type, written, anchors);
                implicitSuperclass(type, node.resolveBinding());
            } else {
                associations.inheritance(type, written, anchors);
            }
        } else {
            assert node.getParent() instanceof EnumConstantDeclaration;
            implicitSuperclass(type, node.resolveBinding());
        }
        return true;
    }

    /** The implicit superclass, in the binding; none for {@code java.lang.Object} itself. */
    private void implicitSuperclass(Type type, ITypeBinding binding) {
        ITypeBinding superclass = binding.getSuperclass();
        if (superclass != null) { // designed value: java.lang.Object, when analysed, has no superclass
            associations.inheritance(type, superclass);
        }
    }
}
