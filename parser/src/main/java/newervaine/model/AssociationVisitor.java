package newervaine.model;

import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnnotationTypeMemberDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.EnhancedForStatement;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.CatchClause;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.SimpleType;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.ImportDeclaration;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.SingleVariableDeclaration;
import org.eclipse.jdt.core.dom.ThrowStatement;
import org.eclipse.jdt.core.dom.TypeDeclaration;
import org.eclipse.jdt.core.dom.UnionType;
import org.eclipse.jdt.core.dom.VariableDeclarationExpression;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.VariableDeclarationStatement;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.Variable;
import org.moosetechnology.model.famix.famixtraits.TTypedEntity;

import java.util.ArrayList;
import java.util.List;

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
    private final MemberResolver members;
    private final SourceAnchors anchors;
    private final Associations associations;

    AssociationVisitor(TypeResolver types, MemberResolver members, SourceAnchors anchors,
            Associations associations) {
        super(types, members, anchors);
        this.types = types;
        this.members = members;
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

    /** One Import per top-level class, interface and enum of the file (G28); a record has no entity, an annotation type no end. */
    @Override
    public boolean visit(ImportDeclaration node) {
        List<Type> importing = new ArrayList<>();
        for (Object each : ((CompilationUnit) node.getRoot()).types()) {
            if (each instanceof TypeDeclaration || each instanceof EnumDeclaration) {
                importing.add(types.entityOf(((AbstractTypeDeclaration) each).resolveBinding()));
            }
        }
        associations.importing(node, importing, anchors);
        return false;
    }

    /** The return type types the method; a constructor has none (G10). {@code void} is the PrimitiveType void. */
    @Override
    public boolean visit(MethodDeclaration node) {
        super.visit(node);
        Method method = members.method(node.resolveBinding());
        if (node.getReturnType2() != null) { // designed value: a constructor has no return type
            associations.typing(method, node.getReturnType2(), anchors);
        }
        node.thrownExceptionTypes().forEach(each ->
                associations.declaredException(method, (org.eclipse.jdt.core.dom.Type) each, anchors));
        return true;
    }

    /**
     * A catch clause: the exception types are caught by the enclosing method (or Initializer); a lambda body counts
     * for the enclosing method, the methods of an anonymous class for themselves.
     */
    @Override
    public boolean visit(CatchClause node) {
        org.eclipse.jdt.core.dom.Type caught = node.getException().getType();
        if (caught instanceof UnionType union) {
            union.types().forEach(each -> associations.caughtException(currentBehaviour(), (org.eclipse.jdt.core.dom.Type) each, anchors));
        } else {
            associations.caughtException(currentBehaviour(), caught, anchors);
        }
        return true;
    }

    /** A throw statement: the static type of the thrown expression is thrown by the enclosing method. */
    @Override
    public boolean visit(ThrowStatement node) {
        associations.thrownException(currentBehaviour(), node.getExpression(), anchors);
        return true;
    }

    /**
     * The type written types an attribute or a local variable. An implicitly typed lambda parameter is typed by its
     * inferred type, anchored on its name (like {@code var}, see {@link #typed}).
     */
    @Override
    public boolean visit(VariableDeclarationFragment node) {
        super.visit(node);
        TTypedEntity variable = variable(node.resolveBinding(), node);
        switch (node.getParent()) {
            case FieldDeclaration field -> associations.typing(variable, field.getType(), anchors);
            case VariableDeclarationStatement statement -> typed(variable, statement.getType(), node.getInitializer(), true);
            case VariableDeclarationExpression expression -> typed(variable, expression.getType(), node.getInitializer(), true);
            default -> { // an implicitly typed lambda parameter
                IVariableBinding binding = node.resolveBinding();
                associations.typing(variable, binding == null ? null : binding.getType(), node.getName(), anchors);
            }
        }
        return true;
    }

    /**
     * A parameter, a catch or lambda parameter, a pattern variable. A multi-catch parameter ({@code A | B e}) has no
     * single written type: no typing (its types are the caught exceptions).
     */
    @Override
    public boolean visit(SingleVariableDeclaration node) {
        super.visit(node);
        if (!(node.getType() instanceof UnionType)) {
            // for (var x : e): the type of x is derived from the type of e
            Expression iterated = node.getParent() instanceof EnhancedForStatement loop ? loop.getExpression() : null;
            typed(variable(node.resolveBinding(), node), node.getType(), iterated, false);
        }
        return true;
    }

    /**
     * Types a variable by its written type. For {@code var}: the inferred type, anchored on {@code var}. JDT gives
     * {@code Object} for a {@code var} whose initializer does not resolve, so the inferred type is trusted only when
     * {@code source} (the initializer, or the iterated expression of a for-each) has a resolved type. Otherwise (never
     * typed from a recovered or missing binding): the type written in the creation that initializes it
     * ({@code var x = new Unk();}), else no typing ({@code var y = lib.make();}).
     * @param initializer true if {@code source} initializes the variable, false if it is the iterated expression
     */
    private void typed(TTypedEntity variable, org.eclipse.jdt.core.dom.Type written, Expression source,
            boolean initializer) {
        if (!(written instanceof SimpleType simple && simple.isVar())) {
            associations.typing(variable, written, anchors);
            return;
        }
        ITypeBinding inferred = written.resolveBinding();
        ITypeBinding known = source == null ? inferred : source.resolveTypeBinding();
        if (known != null && !known.isRecovered() && inferred != null && !inferred.isRecovered()) {
            associations.typing(variable, inferred, written, anchors);
        } else if (initializer && source instanceof ClassInstanceCreation creation
                && creation.getAnonymousClassDeclaration() == null) {
            associations.typing(variable, creation.getType(), written, anchors);
        } // else designed: the type is unknown, no typing
    }

    @Override
    public boolean visit(EnumConstantDeclaration node) {
        super.visit(node);
        associations.typing((TTypedEntity) members.variable(node.resolveVariable()), types.entityOf(node.resolveVariable().getType()));
        return true;
    }

    @Override
    public boolean visit(AnnotationTypeMemberDeclaration node) {
        super.visit(node);
        associations.typing(members.annotationTypeAttribute(node.resolveBinding()), node.getType(), anchors);
        return true;
    }

    /** The variable a declaration made: by binding, by node when JDT gave none (a lambda parameter). */
    private TTypedEntity variable(IVariableBinding binding, org.eclipse.jdt.core.dom.ASTNode declaration) {
        Variable variable = binding == null ? members.variableDeclaredBy(declaration) : members.variableOf(binding);
        return (TTypedEntity) variable;
    }
}
