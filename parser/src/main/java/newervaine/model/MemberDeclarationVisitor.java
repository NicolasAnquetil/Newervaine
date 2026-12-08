package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnnotationTypeMemberDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.Modifier;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SingleVariableDeclaration;
import org.eclipse.jdt.core.dom.SuperFieldAccess;
import org.eclipse.jdt.core.dom.SuperMethodInvocation;
import org.eclipse.jdt.core.dom.SuperMethodReference;
import org.eclipse.jdt.core.dom.ThisExpression;
import org.eclipse.jdt.core.dom.Type;
import org.eclipse.jdt.core.dom.TypeParameter;
import org.eclipse.jdt.core.dom.TypeDeclarationStatement;
import org.eclipse.jdt.core.dom.VariableDeclarationExpression;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.VariableDeclarationStatement;
import org.moosetechnology.model.famix.famixjavaentities.Attribute;
import org.moosetechnology.model.famix.famixjavaentities.ImplicitVariable;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixtraits.TWithTypes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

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
 * initialization block; in an enum constant, the static {@code <Initializer>} of the enum, created only when the
 * constant holds something that needs an owner (an anonymous class, a lambda, a local variable...): an enum
 * constant is not a field initializer (a choice made here; the docs do not cover it). A local or
 * anonymous class is contained in the top of that stack (G37), lambda parameters and catch parameters are
 * LocalVariables of it. {@code isFinal} of a variable is the {@code final} written (not the implicit one of a
 * multi-catch parameter or a resource), as an unresolved lambda has no binding. {@code this} / {@code super}
 * ({@code Outer.this}, {@code Iface.super.m()} included; not the calls {@code this(...)} and {@code super(...)})
 * give one ImplicitVariable per behaviour, anchored on the keyword of its first occurrence (G9, G11). Anchors: a
 * declaration from its first modifier or annotation to its end; a parameter or a local variable from its type to
 * its name or the end of its initializer, without the {@code ;}; one attribute per declarator, from the start
 * of the declaration to the end of the declarator (a choice made here); an enum value is the whole constant. A
 * record (and what it contains) is skipped, as in {@link TypeDeclarationVisitor}.
 * Hooking associations in: this class is not final. {@link AssociationVisitor} extends it, overrides
 * the {@code visit} methods of the nodes it needs, calls {@code super.visit(node)} first, then uses
 * {@link #currentBehaviour()} (the accessor, sender or referencer), {@link #implicitVariable(String)} and
 * {@link MemberResolver#variableOf} / {@link MemberResolver#variableDeclaredBy} (the declared variables, by binding
 * key, or by declaration node when JDT gave no binding).
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
class MemberDeclarationVisitor extends ASTVisitor {

    private static final String THIS = "this";
    private static final String SUPER = "super";

    private final TypeResolver types;
    private final MemberResolver members;
    private final SourceAnchors anchors;
    /** The owners of what is found, innermost first; a supplier so that an owner is created only when needed. */
    private final Deque<Supplier<Method>> behaviours = new ArrayDeque<>();
    private final Map<Method, Map<String, ImplicitVariable>> implicitVariables = new IdentityHashMap<>();
    /** The entity each member or variable declaration node declared (a field or local: its fragment). */
    private final Map<ASTNode, NamedEntity> declared = new IdentityHashMap<>();

    MemberDeclarationVisitor(TypeResolver types, MemberResolver members, SourceAnchors anchors) {
        this.types = types;
        this.members = members;
        this.anchors = anchors;
    }

    /** The member and variable declaration nodes visited and the entity each declared, for the annotations and comments. */
    Map<ASTNode, NamedEntity> declared() {
        return declared;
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
        ((TWithTypes) currentBehaviour()).addTypes(type);
    }

    /** A type parameter of a generic type or method: its anchor runs from the name to the end of its bounds (G1). */
    @Override
    public boolean visit(TypeParameter node) {
        types.typeParameterOf(node.resolveBinding()).setSourceAnchor(anchors.ofNode(node));
        return true;
    }

    @Override
    public boolean visit(MethodDeclaration node) {
        if (node.resolveBinding() == null) {
            return skipUnresolvedMethod(node);
        }
        Method method = members.method(node.resolveBinding());
        IndexedFileAnchor anchor = anchors.ofDeclaration(node);
        method.setSourceAnchor(anchor);
        method.setNumberOfLinesOfCode(anchors.lineCount(anchor));
        declared.put(node, method);
        behaviours.push(() -> method);
        return true;
    }

    /**
     * Invalid source: JDT gives no binding to a method with no return type that is not named like its class.
     * Reported on stderr like a JDT problem, and skipped with its body (no entity, no association).
     */
    protected boolean skipUnresolvedMethod(MethodDeclaration node) {
        System.err.println(anchors.fileName() + ": method '" + node.getName() + "' has no binding (invalid source): skipped");
        return false;
    }

    @Override
    public void endVisit(MethodDeclaration node) {
        if (declared.containsKey(node)) { // a skipped method pushed no behaviour
            behaviours.pop();
        }
    }

    @Override
    public boolean visit(org.eclipse.jdt.core.dom.Initializer node) {
        Method block = members.initializationBlock(declaringClassOf(node), Modifier.isStatic(node.getModifiers()));
        IndexedFileAnchor anchor = anchors.ofDeclaration(node);
        block.setSourceAnchor(anchor);
        block.setNumberOfLinesOfCode(anchors.lineCount(anchor));
        declared.put(node, block);
        behaviours.push(() -> block);
        return true;
    }

    @Override
    public void endVisit(org.eclipse.jdt.core.dom.Initializer node) {
        behaviours.pop();
    }

    private static ITypeBinding declaringClassOf(ASTNode member) {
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
        ITypeBinding owner = declaringClassOf(field);
        Attribute attribute = binding == null // no binding when the type is an unresolved generic type (Missing<A>)
                ? members.attributeDeclaredBy(owner, field.getModifiers(), fragment.getName().getIdentifier(), fragment)
                : (Attribute) members.variable(binding);
        attribute.setSourceAnchor(anchors.ofDeclarator(field, fragment));
        declared.put(fragment, attribute);
        if (fragment.getInitializer() != null) {
            // the initializer belongs to the static or instance <Initializer> of the type (G16)
            Method initializer = members.fieldInitializer(owner, attribute.getIsClassSide());
            behaviours.push(() -> initializer);
        }
    }

    /** From the type (when written) to the end of the declarator, its initializer included. */
    private void local(VariableDeclarationFragment fragment, Type type, boolean isFinal) {
        var variable = members.localVariable(fragment.getName().getIdentifier(), isFinal, currentBehaviour(),
                fragment.resolveBinding(), fragment);
        variable.setSourceAnchor(anchors.ofSpan(type == null ? fragment : type, fragment));
        declared.put(fragment, variable);
    }

    @Override
    public boolean visit(SingleVariableDeclaration node) {
        String name = node.getName().getIdentifier();
        boolean isFinal = Modifier.isFinal(node.getModifiers()); // as written: no binding when the type is unresolved
        // from the type to the name (the modifiers and annotations before the type are not in the range)
        var variable = node.getLocationInParent() == MethodDeclaration.PARAMETERS_PROPERTY
                ? members.parameter(name, isFinal, currentBehaviour(), node.resolveBinding(), node)
                : members.localVariable(name, isFinal, currentBehaviour(), node.resolveBinding(), node);
        variable.setSourceAnchor(anchors.ofSpan(node.getType(), node));
        declared.put(node, variable);
        return true;
    }

    @Override
    public boolean visit(EnumConstantDeclaration node) {
        var value = members.variable(node.resolveVariable());
        value.setSourceAnchor(anchors.ofDeclaration(node));
        declared.put(node, value);
        // not a field initializer: the static <Initializer> of the enum is created only if what the constant
        // holds (an anonymous class, a lambda, a local variable...) needs an owner
        ITypeBinding enumType = ((EnumDeclaration) node.getParent()).resolveBinding();
        behaviours.push(() -> members.fieldInitializer(enumType, true));
        return true;
    }

    @Override
    public void endVisit(EnumConstantDeclaration node) {
        behaviours.pop();
    }

    @Override
    public boolean visit(AnnotationTypeMemberDeclaration node) {
        var element = members.annotationTypeAttribute(node.resolveBinding());
        element.setSourceAnchor(anchors.ofDeclaration(node));
        declared.put(node, element);
        return true;
    }

    @Override
    public boolean visit(ThisExpression node) {
        implicit(THIS, thisKeyword(node));
        return true;
    }

    /** The position of {@code this}; {@code Outer.this}: the keyword is the last token. */
    static int thisKeyword(ThisExpression node) {
        return node.getQualifier() == null
                ? node.getStartPosition()
                : SourceAnchors.endOf(node) - THIS.length();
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
    int keyword(ASTNode qualifier, ASTNode node) {
        return qualifier == null
                ? node.getStartPosition()
                : anchors.indexOf(SUPER, SourceAnchors.endOf(qualifier));
    }

    /** The first occurrence of the keyword in the behaviour creates the ImplicitVariable, anchored on the keyword. */
    private void implicit(String keyword, int start) {
        Method behaviour = currentBehaviour();
        Map<String, ImplicitVariable> mine = implicitVariables.computeIfAbsent(behaviour, key -> new HashMap<>());
        if (!mine.containsKey(keyword)) {
            ImplicitVariable variable = members.implicitVariable(keyword, behaviour);
            variable.setSourceAnchor(anchors.ofRange(start, start + keyword.length()));
            mine.put(keyword, variable);
        }
    }

    /** The owner of what is being visited: the method, Initializer or Initializer block (created if needed). */
    Method currentBehaviour() {
        return behaviours.getFirst().get();
    }

    /**
     * The ImplicitVariable {@code this} or {@code super} of the current behaviour. A subclass that visits the same
     * nodes after calling {@code super.visit(node)} finds it here (created at the first occurrence).
     */
    ImplicitVariable implicitVariable(String keyword) {
        return implicitVariables.get(currentBehaviour()).get(keyword);
    }
}
