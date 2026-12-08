package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.PackageDeclaration;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.VariableDeclarationExpression;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.VariableDeclarationStatement;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;

import java.util.List;
import java.util.Map;

/**
 * Purpose: finds the entity a declaration node declared, once the visitors that create the entities have run: the
 * link between the AST and the model for the annotations and the comments.
 * Collaborators: {@link TypeResolver} (types and anonymous classes, by binding), {@link FamixModel} (packages), the
 * map {@link MemberDeclarationVisitor#declared()} (members and variables); used by {@link AnnotationVisitor} and
 * {@link CommentAttacher}.
 * Invariants: a record and everything in it (nested types included) have no entity.
 * Main API: {@link #declaredBy(ASTNode)}, {@link #annotatedBy(ASTNode)}.
 */
final class DeclaredEntities {

    private final FamixModel model;
    private final TypeResolver types;
    private final Map<ASTNode, NamedEntity> declared;

    DeclaredEntities(FamixModel model, TypeResolver types, Map<ASTNode, NamedEntity> declared) {
        this.model = model;
        this.types = types;
        this.declared = declared;
    }

    /**
     * The one entity this node declares: a type, an anonymous class, a method, an initializer, a variable (a field or
     * local variable by its fragment), an enum value, an annotation type element; null for any other node (designed:
     * most nodes declare nothing).
     */
    NamedEntity declaredBy(ASTNode node) {
        if (inRecord(node)) {
            return null;
        }
        return switch (node) {
            case AbstractTypeDeclaration type -> types.entityOf(type.resolveBinding());
            case AnonymousClassDeclaration anonymous -> types.entityOf(anonymous.resolveBinding());
            default -> declared.get(node);
        };
    }

    /** True for a record and everything in it: not represented, so no entity (not even for a type nested in it). */
    static boolean inRecord(ASTNode node) {
        for (ASTNode each = node; each != null; each = each.getParent()) {
            if (each instanceof RecordDeclaration) {
                return true;
            }
        }
        return false;
    }

    /** The entities the annotations of this declaration node apply to: one per fragment of a field or local declaration. */
    List<NamedEntity> annotatedBy(ASTNode node) {
        return switch (node) {
            case FieldDeclaration field -> ofFragments(field.fragments());
            case VariableDeclarationStatement statement -> ofFragments(statement.fragments());
            case VariableDeclarationExpression expression -> ofFragments(expression.fragments());
            case PackageDeclaration declaration -> List.of(model.packageNamed(declaration.getName().getFullyQualifiedName()));
            default -> declaredBy(node) == null ? List.of() : List.of(declaredBy(node));
        };
    }

    private List<NamedEntity> ofFragments(List<?> fragments) {
        return fragments.stream().map(each -> declaredBy((VariableDeclarationFragment) each)).toList();
    }
}
