package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnnotationTypeMemberDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.ConstructorInvocation;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.Modifier;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SingleVariableDeclaration;
import org.eclipse.jdt.core.dom.SuperConstructorInvocation;
import org.eclipse.jdt.core.dom.SuperFieldAccess;
import org.eclipse.jdt.core.dom.SuperMethodInvocation;
import org.eclipse.jdt.core.dom.SuperMethodReference;
import org.eclipse.jdt.core.dom.ThisExpression;
import org.eclipse.jdt.core.dom.Type;
import org.eclipse.jdt.core.dom.TypeDeclarationStatement;
import org.eclipse.jdt.core.dom.VariableDeclarationExpression;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.VariableDeclarationStatement;
import org.moosetechnology.model.famix.famixjavaentities.Attribute;
import org.moosetechnology.model.famix.famixjavaentities.ImplicitVariable;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixtraits.TWithTypes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Purpose: visits the members and the variables a compilation unit declares and gives each its entity and its
 * source anchor: methods and constructors, {@code <Initializer>}s and initialization blocks, attributes (one per
 * declarator), enum values, annotation type attributes, parameters, local variables (catch and lambda parameters
 * included), and the ImplicitVariables {@code this} / {@code super}. It also gives the local and anonymous
 * classes their container.
 * Collaborators: {@link MemberResolver} creates the entities from the bindings; {@link TypeResolver} gives the
 * type entities; {@link SourceAnchors} the anchors; {@link ModelBuilder} runs it on each unit, after
 * {@link TypeDeclarationVisitor}.
 * Invariants: while visiting, the top of the behaviour stack is the entity that owns what is found: the method;
 * the {@code <Initializer>} of the type (static or instance) in a field initializer; the Initializer of an
 * initialization block; for an enum constant with arguments or a class body, the static {@code <Initializer>} of
 * the enum (a choice made here: the constant is a static field initializer; the docs do not cover it). A local or
 * anonymous class is contained in the top of that stack (G37), lambda parameters and catch parameters are
 * LocalVariables of it. {@code isFinal} of a variable is the {@code final} written (not the implicit one of a
 * multi-catch parameter or a resource), as an unresolved lambda has no binding. {@code this} / {@code super} (qualified or not, as a call {@code this(...)} too) give
 * one ImplicitVariable per behaviour, anchored on the keyword of its first occurrence (G9, G11). Anchors: a
 * declaration from its first modifier or annotation to its end; a parameter or a local variable from its type to
 * its name or the end of its initializer, without the {@code ;}; one attribute per declarator, from the start
 * of the declaration to the end of the declarator (a choice made here); an enum value is the whole constant. A
 * record (and what it contains) is skipped, as in {@link TypeDeclarationVisitor}.
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class MemberDeclarationVisitor extends ASTVisitor {

    private static final String THIS = "this";
    private static final String SUPER = "super";

    private final TypeResolver types;
    private final MemberResolver members;
    private final SourceAnchors anchors;
    private final Deque<Method> behaviours = new ArrayDeque<>();
    private final Map<Method, Map<String, ImplicitVariable>> implicitVariables = new IdentityHashMap<>();

    MemberDeclarationVisitor(TypeResolver types, MemberResolver members, SourceAnchors anchors) {
        this.types = types;
        this.members = members;
        this.anchors = anchors;
    }

    @Override
    public boolean visit(RecordDeclaration node) {
        return false;
    }

    @Override
    public boolean visit(TypeDeclarationStatement node) {
        if (!(node.getDeclaration() instanceof RecordDeclaration)) {
            contain(types.entityOf(((AbstractTypeDeclaration) node.getDeclaration()).resolveBinding()));
        }
        return true;
    }

    @Override
    public boolean visit(AnonymousClassDeclaration node) {
        contain(types.entityOf(node.resolveBinding()));
        return true;
    }

    private void contain(org.moosetechnology.model.famix.famixjavaentities.Type type) {
        ((TWithTypes) behaviours.getFirst()).addTypes(type);
    }

    @Override
    public boolean visit(MethodDeclaration node) {
        Method method = members.method(node.resolveBinding());
        method.setSourceAnchor(anchors.ofDeclaration(node));
        behaviours.push(method);
        return true;
    }

    @Override
    public void endVisit(MethodDeclaration node) {
        behaviours.pop();
    }

    @Override
    public boolean visit(org.eclipse.jdt.core.dom.Initializer node) {
        Method block = members.initializationBlock(declaringClassOf(node), Modifier.isStatic(node.getModifiers()));
        block.setSourceAnchor(anchors.ofDeclaration(node));
        behaviours.push(block);
        return true;
    }

    @Override
    public void endVisit(org.eclipse.jdt.core.dom.Initializer node) {
        behaviours.pop();
    }

    private static org.eclipse.jdt.core.dom.ITypeBinding declaringClassOf(ASTNode member) {
        return member.getParent() instanceof AnonymousClassDeclaration anonymous
                ? anonymous.resolveBinding()
                : ((AbstractTypeDeclaration) member.getParent()).resolveBinding();
    }

    @Override
    public boolean visit(VariableDeclarationFragment node) {
        ASTNode parent = node.getParent();
        if (parent instanceof FieldDeclaration field) {
            attribute(field, node);
        } else if (parent instanceof VariableDeclarationStatement statement) {
            local(node, statement.getType(), Modifier.isFinal(statement.getModifiers()));
        } else if (parent instanceof VariableDeclarationExpression expression) {
            local(node, expression.getType(), Modifier.isFinal(expression.getModifiers()));
        } else {
            local(node, null, false); // an implicitly typed lambda parameter: only a name
        }
        return true;
    }

    @Override
    public void endVisit(VariableDeclarationFragment node) {
        if (initializesField(node)) {
            behaviours.pop();
        }
    }

    private static boolean initializesField(VariableDeclarationFragment node) {
        return node.getParent() instanceof FieldDeclaration && node.getInitializer() != null;
    }

    private void attribute(FieldDeclaration field, VariableDeclarationFragment fragment) {
        IVariableBinding binding = fragment.resolveBinding();
        Attribute attribute = (Attribute) members.variable(binding);
        attribute.setSourceAnchor(anchors.ofDeclarator(field, fragment));
        if (fragment.getInitializer() != null) {
            // the initializer belongs to the static or instance <Initializer> of the type (G16)
            behaviours.push(members.fieldInitializer(binding.getDeclaringClass(), attribute.getIsClassSide()));
        }
    }

    /** From the type (when written) to the end of the declarator, its initializer included. */
    private void local(VariableDeclarationFragment fragment, Type type, boolean isFinal) {
        var variable = members.localVariable(fragment.getName().getIdentifier(), isFinal, behaviours.getFirst());
        variable.setSourceAnchor(anchors.ofSpan(type == null ? fragment : type, fragment));
    }

    @Override
    public boolean visit(SingleVariableDeclaration node) {
        String name = node.getName().getIdentifier();
        boolean isFinal = Modifier.isFinal(node.getModifiers()); // as written: no binding when the type is unresolved
        // from the type to the name (the modifiers and annotations before the type are not in the range)
        var variable = node.getLocationInParent() == MethodDeclaration.PARAMETERS_PROPERTY
                ? members.parameter(name, isFinal, behaviours.getFirst())
                : members.localVariable(name, isFinal, behaviours.getFirst());
        variable.setSourceAnchor(anchors.ofSpan(node.getType(), node));
        return true;
    }

    @Override
    public boolean visit(EnumConstantDeclaration node) {
        members.variable(node.resolveVariable()).setSourceAnchor(anchors.ofDeclaration(node));
        if (isStaticInitialization(node)) {
            behaviours.push(members.fieldInitializer(((EnumDeclaration) node.getParent()).resolveBinding(), true));
        }
        return true;
    }

    @Override
    public void endVisit(EnumConstantDeclaration node) {
        if (isStaticInitialization(node)) {
            behaviours.pop();
        }
    }

    private static boolean isStaticInitialization(EnumConstantDeclaration node) {
        return !node.arguments().isEmpty() || node.getAnonymousClassDeclaration() != null;
    }

    @Override
    public boolean visit(AnnotationTypeMemberDeclaration node) {
        members.annotationTypeAttribute(node.resolveBinding()).setSourceAnchor(anchors.ofDeclaration(node));
        return true;
    }

    @Override
    public boolean visit(ThisExpression node) {
        // Outer.this: the keyword is the last token
        implicit(THIS, node.getQualifier() == null ? node.getStartPosition() : SourceAnchors.endOf(node) - THIS.length());
        return true;
    }

    @Override
    public boolean visit(ConstructorInvocation node) {
        implicit(THIS, node.getStartPosition());
        return true;
    }

    @Override
    public boolean visit(SuperConstructorInvocation node) {
        implicit(SUPER, keyword(node.getExpression(), node));
        return true;
    }

    @Override
    public boolean visit(SuperFieldAccess node) {
        implicit(SUPER, keyword(node.getQualifier(), node));
        return true;
    }

    @Override
    public boolean visit(SuperMethodInvocation node) {
        implicit(SUPER, keyword(node.getQualifier(), node));
        return true;
    }

    @Override
    public boolean visit(SuperMethodReference node) {
        implicit(SUPER, keyword(node.getQualifier(), node));
        return true;
    }

    /** The position of {@code super}: the start of the node, or after its qualifier ({@code Outer.super.m()}). */
    private int keyword(ASTNode qualifier, ASTNode node) {
        return qualifier == null
                ? node.getStartPosition()
                : anchors.indexOf(SUPER, SourceAnchors.endOf(qualifier));
    }

    /** The first occurrence of the keyword in the behaviour creates the ImplicitVariable, anchored on the keyword. */
    private void implicit(String keyword, int start) {
        Method behaviour = behaviours.getFirst();
        Map<String, ImplicitVariable> mine = implicitVariables.computeIfAbsent(behaviour, key -> new HashMap<>());
        if (!mine.containsKey(keyword)) {
            ImplicitVariable variable = members.implicitVariable(keyword, behaviour);
            variable.setSourceAnchor(anchors.ofRange(start, start + keyword.length()));
            mine.put(keyword, variable);
        }
    }
}
