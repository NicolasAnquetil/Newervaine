package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.Annotation;
import org.eclipse.jdt.core.dom.AnnotationTypeMemberDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.Assignment;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.ConstructorInvocation;
import org.eclipse.jdt.core.dom.EnhancedForStatement;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.FieldAccess;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.MarkerAnnotation;
import org.eclipse.jdt.core.dom.MethodInvocation;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.NormalAnnotation;
import org.eclipse.jdt.core.dom.PostfixExpression;
import org.eclipse.jdt.core.dom.PrefixExpression;
import org.eclipse.jdt.core.dom.QualifiedName;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.SingleMemberAnnotation;
import org.eclipse.jdt.core.dom.StructuralPropertyDescriptor;
import org.eclipse.jdt.core.dom.SuperConstructorInvocation;
import org.eclipse.jdt.core.dom.SuperFieldAccess;
import org.eclipse.jdt.core.dom.SuperMethodInvocation;
import org.eclipse.jdt.core.dom.SuperMethodReference;
import org.eclipse.jdt.core.dom.ThisExpression;
import org.eclipse.jdt.core.dom.TypeLiteral;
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
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.Variable;
import org.moosetechnology.model.famix.famixtraits.TAccessible;
import org.moosetechnology.model.famix.famixtraits.TInvocationsReceiver;
import org.moosetechnology.model.famix.famixtraits.TTypedEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Purpose: visits a compilation unit and creates the associations of its declarations and of the code they hold:
 * Inheritance and Implementation of the types (and of the anonymous classes), EntityTyping, Import, the exceptions of
 * methods, and the behavioural associations: Access, Invocation, Reference. It extends {@link MemberDeclarationVisitor}, which creates the declared members and variables and keeps the
 * current behaviour, and replaces it in {@link ModelBuilder} (one pass).
 * The accessor, sender and referencer of an association is {@link #currentBehaviour()}: a lambda body counts for the
 * enclosing method (G39), a field initializer for the {@code <Initializer>}. An Invocation is created when its
 * receiver has been visited ({@code endVisit}), so that the ImplicitVariable {@code this} / {@code super} exists.
 * Annotations are not visited (the AnnotationInstances are made by {@link AnnotationVisitor}), nor the default value
 * of an annotation type member: their constants give no Access (moosetechnology/Famix#1163).
 * Collaborators: {@link Associations} creates the associations; {@link TypeResolver} and {@link MemberResolver}
 * give the entities.
 * Invariants: every {@code visit} override calls {@code super.visit(node)} first, so the entity of the node and the
 * current behaviour exist. A record is skipped (no entity).
 * Main API: used as an {@link org.eclipse.jdt.core.dom.ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class AssociationVisitor extends MemberDeclarationVisitor {

    private static final String THIS = "this";
    private static final String SUPER = "super";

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
        Type type = types.declaredOf(node);
        if (node.getParent() instanceof ClassInstanceCreation creation) {
            org.eclipse.jdt.core.dom.Type written = creation.getType();
            ITypeBinding writtenBinding = written.resolveBinding();
            if (writtenBinding != null && writtenBinding.isInterface()) { // designed value: no binding, an unresolved class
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

    /** The first bound of a type parameter that does not resolve gives its upper bound, once the stub exists. */
    @Override
    public boolean visit(org.eclipse.jdt.core.dom.TypeParameter node) {
        super.visit(node);
        if (!node.typeBounds().isEmpty()) {
            associations.unresolvedBound(types.typeParameterOf(node.resolveBinding()),
                    (org.eclipse.jdt.core.dom.Type) node.typeBounds().get(0));
        }
        return true;
    }

    /** The return type types the method; a constructor has none (G10). {@code void} is the PrimitiveType void. */
    @Override
    public boolean visit(MethodDeclaration node) {
        super.visit(node);
        Method method = (Method) declared().get(node);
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
        if (node.getInitializer() != null) {
            // an initialized local variable is written (G40), a field initializer is written by its <Initializer> (G16)
            associations.access(currentBehaviour(), (TAccessible) variable, () -> anchors.ofNode(node.getName()), true);
        }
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
        if (node.getParent() instanceof EnhancedForStatement) {
            // the loop writes its variable, like an initialized local variable (G40); anchored on the name in the header
            associations.access(currentBehaviour(), (TAccessible) variable(node.resolveBinding(), node),
                    () -> anchors.ofNode(node.getName()), true);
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
        return false; // its default value is not visited (no Access, as for the annotation values)
    }

    // ---- Access ----

    /**
     * A name that stands for a variable (not its declaration, not a member after a dot: those are handled with the
     * expression they belong to): an Access, a write if it is assigned.
     */
    @Override
    public boolean visit(SimpleName node) {
        StructuralPropertyDescriptor where = node.getLocationInParent();
        boolean declaration = where == VariableDeclarationFragment.NAME_PROPERTY
                || where == SingleVariableDeclaration.NAME_PROPERTY
                || where == EnumConstantDeclaration.NAME_PROPERTY;
        if (node.resolveBinding() instanceof IVariableBinding variable && !declaration) {
            access(variable, node, isWritten(node));
        }
        return false;
    }

    /**
     * {@code a.b.c}: an Access to {@code c} (the last name), then what qualifies it: an Access to {@code b} and
     * {@code a} when variables; a Reference to the type when the qualifier is a type name ({@code Foo.CONST}). A name
     * that is a type or a package (not an expression) gives nothing.
     */
    @Override
    public boolean visit(QualifiedName node) {
        IBinding binding = node.resolveBinding();
        if (binding instanceof IVariableBinding variable) {
            access(variable, node.getName(), isWritten(node));
            qualifier(node.getQualifier());
        } else if (binding == null && node.getLocationInParent() != SimpleType.NAME_PROPERTY) {
            // a field of an unresolved type: x.field, Bar.CONST (not the name of the type of lib.Missing<A>)
            unresolvedAccess(node.getQualifier(), node.getName(), isWritten(node));
            qualifier(node.getQualifier());
        }
        return false;
    }

    /** The qualifier of a field: a type name is a Reference, any other name or expression is visited. */
    private void qualifier(Expression qualifier) {
        if (namesType(qualifier)) {
            associations.reference(currentBehaviour(), (Name) qualifier, anchors);
        } else {
            qualifier.accept(this);
        }
    }

    /** True if the expression is a name that stands for a type (resolved or not), not for a variable or a package. */
    private static boolean namesType(Expression expression) {
        return expression instanceof Name name
                && (name.resolveBinding() instanceof ITypeBinding || TypeResolver.namesUnresolvedType(name));
    }

    /** {@code expression.field}: an Access to the field, then the expression. */
    @Override
    public boolean visit(FieldAccess node) {
        IVariableBinding field = node.resolveFieldBinding();
        if (field != null) {
            access(field, node.getName(), isWritten(node));
        } else {
            unresolvedAccess(node.getExpression(), node.getName(), isWritten(node));
        }
        node.getExpression().accept(this);
        return false;
    }

    /** {@code super.field}: an Access to {@code super}, then to the field. */
    @Override
    public boolean visit(SuperFieldAccess node) {
        super.visit(node);
        accessToKeyword(SUPER, keyword(node.getQualifier(), node));
        IVariableBinding field = node.resolveFieldBinding();
        if (field != null) { // designed value: null when the field does not resolve
            access(field, node.getName(), isWritten(node));
        }
        return false; // the name is done: visiting it would repeat the Access
    }

    /** Each use of {@code this} is an Access to the ImplicitVariable (G9); {@code this.x} gives one to {@code this} and one to {@code x}. */
    @Override
    public boolean visit(ThisExpression node) {
        super.visit(node);
        accessToKeyword(THIS, thisKeyword(node));
        return true;
    }

    @Override
    public boolean visit(SuperMethodReference node) {
        super.visit(node);
        accessToKeyword(SUPER, keyword(node.getQualifier(), node));
        return true;
    }

    private void accessToKeyword(String keyword, int start) {
        associations.access(currentBehaviour(), implicitVariable(keyword),
                () -> anchors.ofRange(start, start + keyword.length()), false);
    }

    /** The Access to a variable used at {@code name}; none for what has no entity (the {@code length} of an array, a field of a record). */
    private void access(IVariableBinding binding, ASTNode name, boolean isWrite) {
        TAccessible variable = accessible(binding);
        if (variable != null) { // designed value: no entity for the length of an array or a member of a record
            associations.access(currentBehaviour(), variable, () -> anchors.ofNode(name), isWrite);
        }
    }

    /**
     * The Access to a field of an unresolved type: the stub the use made, found at the end of the run. The owner is
     * known only when the qualifier has an unresolved type or is an unresolved type name.
     */
    private void unresolvedAccess(Expression qualifier, SimpleName field, boolean isWrite) {
        String owner = TypeResolver.unresolvedOwner(qualifier);
        if (owner != null) { // designed value: null when the qualifier has no unresolved type
            members.unresolvedAttribute(owner, field.getIdentifier(), TypeResolver.namesUnresolvedType(qualifier));
            associations.unresolvedAccess(currentBehaviour(), owner, field.getIdentifier(),
                    () -> anchors.ofNode(field), isWrite);
        }
    }

    /** The entity of a variable binding: a field (declared or stub), a parameter or a local variable; null when it has none. */
    private TAccessible accessible(IVariableBinding binding) {
        if (binding.isField()) {
            ITypeBinding owner = binding.getDeclaringClass();
            if (owner == null || !TypeResolver.hasEntity(owner)) {
                return null; // designed value: the length of an array, a member of a record
            }
            return (TAccessible) members.variable(binding);
        }
        return (TAccessible) members.variableOf(binding);
    }

    /** True if the expression is the target of an assignment (any operator) or of {@code ++} / {@code --}. */
    private static boolean isWritten(Expression expression) {
        ASTNode parent = expression.getParent();
        return switch (parent) {
            case Assignment assignment -> assignment.getLeftHandSide() == expression;
            case PrefixExpression prefix -> prefix.getOperator() == PrefixExpression.Operator.INCREMENT
                    || prefix.getOperator() == PrefixExpression.Operator.DECREMENT;
            case PostfixExpression ignored -> true; // ++ and -- are the only postfix operators
            default -> false;
        };
    }

    /** Annotations are not visited: their constants are not accesses, the metamodel has no source for them (Famix#1163). */
    @Override
    public boolean visit(MarkerAnnotation node) {
        return false;
    }

    @Override
    public boolean visit(NormalAnnotation node) {
        return false;
    }

    @Override
    public boolean visit(SingleMemberAnnotation node) {
        return false;
    }

    // ---- Invocation and Reference ----

    /**
     * A call: the Invocation, once the receiver has been visited. A type name as receiver ({@code Foo.m()}) is a
     * Reference to the type and the receiver of the Invocation. A call that does not resolve gives an Invocation only
     * on a receiver of an unresolved type, to the stub the use made.
     */
    @Override
    public void endVisit(MethodInvocation node) {
        Expression receiver = node.getExpression();
        if (receiver != null && namesType(receiver)) {
            associations.reference(currentBehaviour(), (Name) receiver, anchors);
        }
        IMethodBinding method = node.resolveMethodBinding();
        if (method != null) {
            invoke(method, receiver == null ? null : receiverOf(receiver), node, node.typeArguments());
        } else if (receiver != null) {
            unresolvedInvocation(node, receiver);
        }
    }

    /** {@code super.m()}: an Access to {@code super}, which is the receiver of the Invocation. */
    @Override
    public boolean visit(SuperMethodInvocation node) {
        super.visit(node);
        accessToKeyword(SUPER, keyword(node.getQualifier(), node));
        return true;
    }

    /** The candidate is the method found from the superclass (the compiler's resolution). */
    @Override
    public void endVisit(SuperMethodInvocation node) {
        IMethodBinding method = node.resolveMethodBinding();
        if (method != null) { // designed value: null when the method does not resolve
            invoke(method, implicitVariable(SUPER), node, node.typeArguments());
        }
    }

    /** {@code this(...)}: the Invocation of the constructor, from {@code this} to the closing parenthesis; none receiver. */
    @Override
    public boolean visit(ConstructorInvocation node) {
        IMethodBinding constructor = node.resolveConstructorBinding();
        if (constructor != null) { // designed value: null when the constructor does not resolve
            invoke(constructor, null, node, () -> anchors.ofCall(node), node.typeArguments());
        }
        return true;
    }

    /** {@code super(...)} written: an Invocation of the constructor; the implicit {@code super()} is not one (G17). */
    @Override
    public boolean visit(SuperConstructorInvocation node) {
        IMethodBinding constructor = node.resolveConstructorBinding();
        if (constructor != null) { // designed value: null when the constructor does not resolve
            invoke(constructor, null, node, () -> anchors.ofCall(node), node.typeArguments());
        }
        return true;
    }

    /**
     * {@code new X(...)}: a Reference to X (to the supertype written, for an anonymous class) and an Invocation of
     * the constructor, anchored on the class name. {@code new C(args) { }} invokes the constructor of C;
     * {@code new I() { }} (an interface) none (G42). An unresolved type: the Invocation of its stub constructor,
     * anonymous or not.
     */
    @Override
    public boolean visit(ClassInstanceCreation node) {
        org.eclipse.jdt.core.dom.Type written = node.getType();
        associations.reference(currentBehaviour(), written, anchors);
        IMethodBinding constructor = node.resolveConstructorBinding();
        boolean anonymous = node.getAnonymousClassDeclaration() != null;
        if (constructor != null) {
            if (!anonymous) {
                invoke(constructor, null, node, () -> anchors.ofNode(written), node.typeArguments());
            } else if (!written.resolveBinding().isInterface()) {
                IMethodBinding invoked = superConstructor(constructor);
                if (invoked != null) { // designed value: none when the superclass has no declared constructor
                    invoke(invoked, null, node, () -> anchors.ofNode(written), List.of());
                }
            }
        } else {
            String owner = ReferencedTypesVisitor.unresolvedCreated(node); // anonymous or not: the call of the constructor
            if (owner != null) { // designed value: null when the type is not an unresolved simple type
                String name = ReferencedTypesVisitor.simpleName(owner);
                String signature = ReferencedTypesVisitor.callSignature(name, node.arguments());
                members.unresolvedMethod(owner, name, signature, false);
                associations.unresolvedInvocation(currentBehaviour(), null, owner, signature,
                        () -> anchors.ofNode(written));
            }
        }
        return true;
    }

    /**
     * The constructor of the superclass that an anonymous class passes its arguments to: JDT gives the anonymous
     * class its own constructor, with the same parameters. Null if the superclass declares no such constructor (the
     * default constructor has no entity).
     */
    private static IMethodBinding superConstructor(IMethodBinding anonymousConstructor) {
        ITypeBinding[] parameters = anonymousConstructor.getParameterTypes();
        for (IMethodBinding each : anonymousConstructor.getDeclaringClass().getSuperclass().getDeclaredMethods()) {
            if (each.isConstructor() && !each.isDefaultConstructor() && sameTypes(each.getParameterTypes(), parameters)) {
                return each;
            }
        }
        return null;
    }

    private static boolean sameTypes(ITypeBinding[] left, ITypeBinding[] right) {
        if (left.length != right.length) {
            return false;
        }
        for (int i = 0; i < left.length; i++) {
            if (!left[i].getErasure().isEqualTo(right[i].getErasure())) {
                return false;
            }
        }
        return true;
    }

    /** {@code Foo.class}: a Reference to the type, anchored on it as written. */
    @Override
    public boolean visit(TypeLiteral node) {
        associations.reference(currentBehaviour(), node.getType(), anchors);
        return true;
    }

    private void invoke(IMethodBinding method, TInvocationsReceiver receiver, ASTNode node, List<?> typeArguments) {
        invoke(method, receiver, node, () -> anchors.ofNode(node), typeArguments);
    }

    /**
     * The Invocation of the method the compiler resolved (never null); none when the method has no
     * entity (the default constructor G17, {@code values()} / {@code valueOf} of an enum, a method of an array or a
     * record). A call of a generic method is a ParametricInvocation, with the type arguments written
     * ({@code typeArguments}) or inferred.
     */
    private void invoke(IMethodBinding method, TInvocationsReceiver receiver, ASTNode node,
            Supplier<IndexedFileAnchor> anchor, List<?> typeArguments) {
        if (hasEntity(method)) {
            associations.invocation(currentBehaviour(), receiver, members.method(method), anchor,
                    associations.methodArguments(method, typeArguments), anchors);
        }
    }

    private static boolean hasEntity(IMethodBinding method) {
        ITypeBinding owner = method.getDeclaringClass();
        boolean enumMethod = owner.isEnum() && owner.isFromSource() && !MemberResolver.declarationOf(method).isConstructor()
                && (method.getName().equals("values") || method.getName().equals("valueOf"));
        return !owner.isArray() && TypeResolver.hasEntity(owner) && !MemberResolver.declarationOf(method).isDefaultConstructor() && !enumMethod;
    }

    /** The receiver as written: a variable, {@code this}, {@code super}, the type of {@code Foo.m()}; none for a call result or a cast. */
    private TInvocationsReceiver receiverOf(Expression receiver) {
        return switch (receiver) {
            case ThisExpression ignored -> implicitVariable(THIS);
            case SuperFieldAccess access -> (TInvocationsReceiver) accessibleOrNull(access.resolveFieldBinding());
            case FieldAccess access -> (TInvocationsReceiver) accessibleOrNull(access.resolveFieldBinding());
            case Name name when name.resolveBinding() instanceof IVariableBinding variable ->
                    (TInvocationsReceiver) accessible(variable);
            case Name name when name.resolveBinding() instanceof ITypeBinding type && TypeResolver.hasEntity(type) ->
                    types.entityOf(type) instanceof TInvocationsReceiver typeReceiver ? typeReceiver : null;
            default -> null;
        };
    }

    private TAccessible accessibleOrNull(IVariableBinding binding) {
        return binding == null ? null : accessible(binding);
    }

    /** A call on an unresolved type: the Invocation of the stub the use made, through a variable or the type name. */
    private void unresolvedInvocation(MethodInvocation node, Expression receiver) {
        String owner = TypeResolver.unresolvedOwner(receiver);
        if (owner != null) { // designed value: null when the receiver has no unresolved type
            String name = node.getName().getIdentifier();
            String signature = ReferencedTypesVisitor.callSignature(name, node.arguments());
            boolean classSide = TypeResolver.namesUnresolvedType(receiver);
            members.unresolvedMethod(owner, name, signature, classSide);
            Supplier<TInvocationsReceiver> typeOrVariable = classSide
                    ? () -> (TInvocationsReceiver) types.unresolvedType(owner)
                    : receiverSupplier(receiverOf(receiver));
            associations.unresolvedInvocation(currentBehaviour(), typeOrVariable, owner, signature,
                    () -> anchors.ofNode(node));
        }
    }

    private static Supplier<TInvocationsReceiver> receiverSupplier(TInvocationsReceiver receiver) {
        return receiver == null ? null : () -> receiver;
    }


    /** The variable a declaration made: by binding, by node when JDT gave none (a lambda parameter). */
    private TTypedEntity variable(IVariableBinding binding, ASTNode declaration) {
        Variable variable = binding == null ? members.variableDeclaredBy(declaration) : members.variableOf(binding);
        return (TTypedEntity) variable;
    }
}
