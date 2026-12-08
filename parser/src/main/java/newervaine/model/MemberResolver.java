package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.Modifier;
import org.eclipse.jdt.core.dom.SingleVariableDeclaration;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute;
import org.moosetechnology.model.famix.famixjavaentities.Interface;
import org.moosetechnology.model.famix.famixjavaentities.Attribute;
import org.moosetechnology.model.famix.famixjavaentities.EnumValue;
import org.moosetechnology.model.famix.famixjavaentities.ImplicitVariable;
import org.moosetechnology.model.famix.famixjavaentities.Initializer;
import org.moosetechnology.model.famix.famixjavaentities.LocalVariable;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Parameter;
import org.moosetechnology.model.famix.famixjavaentities.ParametricMethod;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.Variable;
import org.moosetechnology.model.famix.famixtraits.TWithAttributes;
import org.moosetechnology.model.famix.famixtraits.TWithEnumValues;
import org.moosetechnology.model.famix.famixtraits.TWithImplicitVariables;
import org.moosetechnology.model.famix.famixtraits.TWithLocalVariables;
import org.moosetechnology.model.famix.famixtraits.TWithMethods;
import org.moosetechnology.model.famix.famixtraits.TWithParameters;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * Purpose: the one place that turns a JDT method or variable binding into a FamixJava member entity: Methods
 * (constructors included), Attributes, EnumValues, AnnotationTypeAttributes, Initializers, and the variables of a
 * behaviour (Parameters, LocalVariables, ImplicitVariables). Declared members and stubs (members of library types).
 * Collaborators: {@link FamixModel} (repository), {@link TypeResolver} (the entity of the owner type); used by
 * {@link MemberDeclarationVisitor} (declared members) and {@link ReferencedTypesVisitor} (stubs).
 * Invariants: one Method or field entity per binding key of its declaration (so every use of a library method
 * shares one stub); no default constructor (G17). Every variable (field, parameter, local variable) is found by the
 * key of its binding; one whose binding is missing (a lambda parameter whose interface does not resolve) by its
 * declaration node. A declared member gets its modifiers from its binding, plus
 * the implicit ones of interface members (public; fields static and final; a method without body abstract). A
 * stub has {@code isStub}, its {@code isClassSide} from the binding, and no other modifier nor visibility.
 * Stub signature (docs/traits/TCanBeStub.md, decision on #19): the one of the library declaration when the method
 * resolves ({@code add(E)}), else name plus the argument types at the call site. Members of an unresolved type
 * (no classpath) are stubs made from the use, created by {@link #createUnresolvedMembers()} once the stubs of the
 * unresolved types exist: one entity per (stub type, signature) or (stub type, name); {@code isClassSide} when
 * used through the type name ({@code Type.m()}, {@code Type.CONST}).
 * Signatures (docs/traits/THasSignature.md): simple type names, {@code ", "} separator, type variables by
 * name, type arguments, arrays and varargs written as in Java; a constructor is {@code X(...)}.
 * A generic method (or constructor) is a ParametricMethod; its TypeParameters are made with it ({@link TypeResolver#declareTypeParameters}).
 * Main API: {@link #method(IMethodBinding)}, {@link #variable(IVariableBinding)},
 * {@link #annotationTypeAttribute(IMethodBinding)}, {@link #fieldInitializer(Type, boolean)},
 * {@link #initializationBlock(Type, boolean)}, {@link #parameter}, {@link #localVariable},
 * {@link #implicitVariable}, {@link #variableOf(IVariableBinding)}, {@link #variableDeclaredBy(ASTNode)},
 * {@link #unresolvedMethod}, {@link #unresolvedAttribute}.
 */
public final class MemberResolver {

    static final String INITIALIZER_NAME = "<Initializer>";

    private final FamixModel model;
    private final TypeResolver types;
    private final Map<String, Method> methods = new HashMap<>();
    private final Map<String, Variable> variables = new HashMap<>();
    private final Map<ASTNode, Variable> variablesByNode = new IdentityHashMap<>();
    private final Map<String, AnnotationTypeAttribute> annotationTypeAttributes = new HashMap<>();
    private final Map<String, String[]> unresolvedElements = new LinkedHashMap<>();
    private final Map<String, AnnotationTypeAttribute> unresolvedElementStubs = new HashMap<>();
    private final Map<String, UnresolvedMember> unresolvedMembers = new LinkedHashMap<>();
    /** The {@code <Initializer>} of the field initializers of a type, static and instance, by type entity. */
    private final Map<Type, Initializer[]> fieldInitializers = new IdentityHashMap<>();
    private final Map<Type, Map<String, Method>> methodsDeclaredBy = new IdentityHashMap<>();
    /** The stubs {@link #createUnresolvedMembers()} made, by (type name, signature) or (type name, field name). */
    private final Map<String, Method> unresolvedMethodStubs = new HashMap<>();
    private final Map<String, Attribute> unresolvedAttributeStubs = new HashMap<>();

    public MemberResolver(FamixModel model, TypeResolver types) {
        this.model = model;
        this.types = types;
    }

    /** True if members of this type are stubs: a library type that has an entity. */
    static boolean hasStubMembers(ITypeBinding owner) {
        return !owner.isFromSource() && !owner.isRecovered() && !owner.isArray();
    }

    /**
     * The declaration a method binding stands for. For a diamond creation ({@code new HashSet<>()}) in a context JDT
     * cannot infer (the argument of an unresolved call) the binding is a synthetic generic method named
     * {@code <factory>}: the declaration is then the constructor of the class with the same parameter types.
     */
    static IMethodBinding declarationOf(IMethodBinding binding) {
        IMethodBinding declaration = binding.getMethodDeclaration();
        if (!declaration.getName().equals(FACTORY)) {
            return declaration;
        }
        ITypeBinding[] parameters = declaration.getParameterTypes();
        for (IMethodBinding each : declaration.getDeclaringClass().getTypeDeclaration().getDeclaredMethods()) {
            if (each.isConstructor() && sameErasures(each.getParameterTypes(), parameters)) {
                return each;
            }
        }
        return declaration;
    }

    /** The name JDT gives the synthetic method of a diamond creation. */
    private static final String FACTORY = "<factory>";

    private static boolean sameErasures(ITypeBinding[] left, ITypeBinding[] right) {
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

    /** The Method (or constructor) of this binding, declared or stub, created if needed. */
    public Method method(IMethodBinding binding) {
        IMethodBinding declaration = declarationOf(binding);
        Method existing = methods.get(declaration.getKey());
        if (existing != null) {
            return existing;
        }
        Method created = declaration.isGenericMethod() ? new ParametricMethod() : new Method();
        created.setName(declaration.getName());
        created.setSignature(signatureOf(declaration));
        ITypeBinding owner = declaration.getDeclaringClass();
        created.setParentType((TWithMethods) types.entityOf(owner));
        if (owner.isFromSource()) {
            setDeclaredModifiers(created, declaration, owner);
        } else {
            created.setIsStub(true);
            created.setIsClassSide(Modifier.isStatic(declaration.getModifiers()));
        }
        methods.put(declaration.getKey(), created);
        model.repository().add(created);
        if (created instanceof ParametricMethod generic) {
            types.declareTypeParameters(generic, declaration.getTypeParameters(), !owner.isFromSource());
        }
        return created;
    }

    /**
     * The Method of a declaration JDT gave no binding (invalid source: no return type, and not named like its class).
     * Built from the declaration node: name, modifiers, the signature from the resolved types of its parameters, no
     * return type; found by a synthetic key, the declaring type and the signature. Everything inside it is resolved
     * by JDT as usual.
     */
    public Method methodDeclaredBy(MethodDeclaration node, Type owner) {
        StringJoiner signature = new StringJoiner(", ", node.getName().getIdentifier() + "(", ")");
        for (Object each : node.parameters()) {
            SingleVariableDeclaration parameter = (SingleVariableDeclaration) each;
            IVariableBinding binding = parameter.resolveBinding();
            if (binding == null) { // designed value: a parameter JDT gave no binding is written as it is
                signature.add(parameter.getType().toString() + (parameter.isVarargs() ? "..." : ""));
            } else {
                signature.add(parameter.isVarargs() ? written(binding.getType().getComponentType()) + "..."
                        : written(binding.getType()));
            }
        }
        Map<String, Method> declaredIn = methodsDeclaredBy.computeIfAbsent(owner, type -> new HashMap<>());
        Method existing = declaredIn.get(signature.toString());
        if (existing != null) {
            return existing;
        }
        Method created = new Method();
        created.setName(node.getName().getIdentifier());
        created.setSignature(signature.toString());
        created.setParentType((TWithMethods) owner);
        setDeclaredModifiers(created, node.getModifiers(), isInterface(owner));
        declaredIn.put(signature.toString(), created);
        model.repository().add(created);
        return created;
    }

    private static void setDeclaredModifiers(Method method, IMethodBinding declaration, ITypeBinding owner) {
        setDeclaredModifiers(method, declaration.getModifiers(), owner.isInterface());
    }

    /** An interface or an annotation type, as JDT's {@code isInterface}. */
    private static boolean isInterface(Type owner) {
        return owner instanceof Interface || owner instanceof AnnotationType;
    }

    private static void setDeclaredModifiers(Method method, int modifiers, boolean inInterface) {
        boolean isPrivate = Modifier.isPrivate(modifiers);
        boolean isDefault = Modifier.isDefault(modifiers);
        boolean isStatic = Modifier.isStatic(modifiers);
        // an interface member is implicitly public, and abstract when it has no body (G20, G19)
        method.setVisibility(inInterface && !isPrivate ? "public" : TypeResolver.visibilityOf(modifiers));
        method.setIsAbstract(Modifier.isAbstract(modifiers) || (inInterface && !isDefault && !isStatic && !isPrivate));
        method.setIsClassSide(isStatic);
        method.setIsFinal(Modifier.isFinal(modifiers));
        method.setIsSynchronized(Modifier.isSynchronized(modifiers));
        if (isDefault) {
            method.setKind("default"); // the only kind FamixJava sets (G26)
        }
    }

    /**
     * The Attribute, or EnumValue for an enum constant, of this field binding, declared or stub, created if needed.
     */
    public Variable variable(IVariableBinding binding) {
        IVariableBinding declaration = binding.getVariableDeclaration();
        Variable existing = variables.get(declaration.getKey());
        if (existing != null) {
            return existing;
        }
        ITypeBinding owner = declaration.getDeclaringClass();
        Type ownerEntity = types.entityOf(owner);
        Variable created;
        if (declaration.isEnumConstant()) {
            EnumValue value = new EnumValue();
            value.setParentEnum((TWithEnumValues) ownerEntity);
            value.setIsStub(!owner.isFromSource());
            created = value;
        } else {
            created = owner.isFromSource() ? declaredAttribute(ownerEntity, declaration.getModifiers())
                    : stubAttribute(ownerEntity, declaration.getModifiers());
        }
        created.setName(declaration.getName());
        variables.put(declaration.getKey(), created);
        model.repository().add(created);
        return created;
    }

    /**
     * The Attribute of a field JDT gave no binding for (its type is an unresolved generic type, {@code Missing<A>}),
     * found by its declaration node, as the variables whose binding is missing.
     */
    public Attribute attributeDeclaredBy(Type owner, int modifiers, String name, ASTNode declaration) {
        Attribute attribute = declaredAttribute(owner, modifiers);
        attribute.setName(name);
        variablesByNode.put(declaration, attribute);
        model.repository().add(attribute);
        return attribute;
    }

    private static Attribute declaredAttribute(Type owner, int modifiers) {
        Attribute attribute = new Attribute();
        attribute.setParentType((TWithAttributes) owner);
        if (isInterface(owner)) { // fields of an interface are implicitly public static final (G20)
            attribute.setVisibility("public");
            attribute.setIsClassSide(true);
            attribute.setIsFinal(true);
        } else {
            attribute.setVisibility(TypeResolver.visibilityOf(modifiers));
            attribute.setIsClassSide(Modifier.isStatic(modifiers));
            attribute.setIsFinal(Modifier.isFinal(modifiers));
        }
        attribute.setIsTransient(Modifier.isTransient(modifiers));
        attribute.setIsVolatile(Modifier.isVolatile(modifiers));
        return attribute;
    }

    private static Attribute stubAttribute(Type owner, int modifiers) {
        Attribute attribute = new Attribute();
        attribute.setParentType((TWithAttributes) owner);
        attribute.setIsStub(true);
        attribute.setIsClassSide(Modifier.isStatic(modifiers));
        return attribute;
    }

    /** The element of an annotation type declared by this method binding; a stub for a library annotation type. */
    public AnnotationTypeAttribute annotationTypeAttribute(IMethodBinding binding) {
        return annotationTypeAttributes.computeIfAbsent(binding.getMethodDeclaration().getKey(), key -> {
            AnnotationTypeAttribute attribute = new AnnotationTypeAttribute();
            attribute.setName(binding.getName());
            attribute.setIsStub(!binding.getDeclaringClass().isFromSource());
            attribute.setParentType((TWithAttributes) types.entityOf(binding.getDeclaringClass()));
            model.repository().add(attribute);
            return attribute;
        });
    }

    /**
     * The {@code <Initializer>} of the field initializers of a type (G16), static or instance, created on first
     * request: no anchor, no visibility; the caller asks only when there is such an initializer.
     */
    public Initializer fieldInitializer(Type owner, boolean classSide) {
        Initializer[] initializers = fieldInitializers.computeIfAbsent(owner, type -> new Initializer[2]);
        int index = classSide ? 1 : 0;
        if (initializers[index] == null) {
            initializers[index] = newInitializer(owner, classSide);
        }
        return initializers[index];
    }

    /** A new Initializer for one initialization block ({@code static { }} or {@code { }}) of a type. */
    public Initializer initializationBlock(Type owner, boolean classSide) {
        Initializer block = newInitializer(owner, classSide);
        block.setIsInitializationBlock(true);
        return block;
    }

    private Initializer newInitializer(Type owner, boolean classSide) {
        Initializer initializer = new Initializer();
        initializer.setName(INITIALIZER_NAME);
        initializer.setSignature(INITIALIZER_NAME + "()");
        initializer.setIsClassSide(classSide);
        initializer.setParentType((TWithMethods) owner);
        model.repository().add(initializer);
        return initializer;
    }

    /**
     * A Parameter of a method or constructor.
     * @param binding its binding, null if JDT has none
     * @param declaration its declaration node, the key when there is no binding
     */
    public Parameter parameter(String name, boolean isFinal, Method owner, IVariableBinding binding,
            ASTNode declaration) {
        Parameter parameter = new Parameter();
        parameter.setName(name);
        parameter.setIsFinal(isFinal);
        parameter.setParentBehaviouralEntity((TWithParameters) owner);
        model.repository().add(parameter);
        register(parameter, binding, declaration);
        return parameter;
    }

    /**
     * A LocalVariable (catch, lambda and pattern variables too) of the enclosing method or Initializer.
     * @param binding its binding, null if JDT has none (a lambda parameter whose interface does not resolve)
     * @param declaration its declaration node, the key when there is no binding
     */
    public LocalVariable localVariable(String name, boolean isFinal, Method owner, IVariableBinding binding,
            ASTNode declaration) {
        LocalVariable variable = new LocalVariable();
        variable.setName(name);
        variable.setIsFinal(isFinal);
        variable.setParentBehaviouralEntity((TWithLocalVariables) owner);
        model.repository().add(variable);
        register(variable, binding, declaration);
        return variable;
    }

    private void register(Variable variable, IVariableBinding binding, ASTNode declaration) {
        Variable previous = binding == null
                ? variablesByNode.put(declaration, variable)
                : variables.put(binding.getVariableDeclaration().getKey(), variable);
        if (previous != null) {
            throw new IllegalStateException("two variables with the same key: " + variable.getName());
        }
    }

    /** The Parameter, LocalVariable or field of this binding, once declared. */
    public Variable variableOf(IVariableBinding binding) {
        return variables.get(binding.getVariableDeclaration().getKey());
    }

    /** The Parameter or LocalVariable declared by this node, when JDT gave no binding for it. */
    public Variable variableDeclaredBy(ASTNode declaration) {
        return variablesByNode.get(declaration);
    }

    /** The ImplicitVariable {@code this} or {@code super} of a method or Initializer. */
    public ImplicitVariable implicitVariable(String name, Method owner) {
        ImplicitVariable variable = new ImplicitVariable();
        variable.setName(name);
        variable.setParentBehaviouralEntity((TWithImplicitVariables) owner);
        model.repository().add(variable);
        return variable;
    }

    private record UnresolvedMember(String typeName, String name, String signature, boolean classSide) { }

    /**
     * Records the use of a method (or constructor) of an unresolved type, known by the name
     * {@link TypeResolver#unresolved} uses; {@code signature} is name plus the argument types at the call site. One stub per (type, signature),
     * class side if one use is through the type name.
     */
    public void unresolvedMethod(String typeName, String name, String signature, boolean classSide) {
        types.unresolved(typeName, TypeResolver.UseKind.CLASS);
        unresolvedMembers.merge(typeName + "#" + signature, new UnresolvedMember(typeName, name, signature, classSide),
                MemberResolver::merged);
    }

    /** Records the use of a field of an unresolved type; one stub per (type, name). */
    public void unresolvedAttribute(String typeName, String name, boolean classSide) {
        types.unresolved(typeName, TypeResolver.UseKind.CLASS);
        unresolvedMembers.merge(typeName + "." + name, new UnresolvedMember(typeName, name, null, classSide),
                MemberResolver::merged);
    }

    private static UnresolvedMember merged(UnresolvedMember known, UnresolvedMember other) {
        return new UnresolvedMember(known.typeName, known.name, known.signature, known.classSide || other.classSide);
    }

    /**
     * Records the use of an element ({@code x} in {@code @lib.Missing(x = 1)}, {@code value} for the single-element form)
     * of an unresolved annotation type, known by the name {@link TypeResolver#unresolved} uses. One stub per (type, name).
     */
    public void unresolvedElement(String typeName, String name) {
        unresolvedElements.putIfAbsent(typeName + "#" + name, new String[] {typeName, name});
    }

    /** Creates the stubs of the recorded members; to call after {@link TypeResolver#createUnresolvedTypes(TypeLookup)}. */
    public void createUnresolvedMembers() {
        unresolvedMembers.values().forEach(this::createUnresolved);
        unresolvedMembers.clear();
        unresolvedElements.forEach((key, use) -> {
            AnnotationTypeAttribute element = new AnnotationTypeAttribute();
            element.setName(use[1]);
            element.setIsStub(true);
            element.setParentType((TWithAttributes) types.unresolvedType(use[0]));
            model.repository().add(element);
            unresolvedElementStubs.put(key, element);
        });
        unresolvedElements.clear();
    }

    /** The stub of an element of an unresolved annotation type, as {@link #unresolvedElement} recorded it; after {@link #createUnresolvedMembers()}. */
    AnnotationTypeAttribute unresolvedElementStub(String typeName, String name) {
        return unresolvedElementStubs.get(typeName + "#" + name);
    }

    private void createUnresolved(UnresolvedMember use) {
        Type owner = types.unresolvedType(use.typeName);
        if (use.signature == null) {
            Attribute attribute = new Attribute();
            attribute.setName(use.name);
            attribute.setIsStub(true);
            attribute.setIsClassSide(use.classSide);
            attribute.setParentType((TWithAttributes) owner);
            model.repository().add(attribute);
            unresolvedAttributeStubs.put(use.typeName + "." + use.name, attribute);
        } else {
            Method method = new Method();
            method.setName(use.name);
            method.setSignature(use.signature);
            method.setIsStub(true);
            method.setIsClassSide(use.classSide);
            method.setParentType((TWithMethods) owner);
            model.repository().add(method);
            unresolvedMethodStubs.put(use.typeName + "#" + use.signature, method);
        }
    }

    /** The stub of a method of an unresolved type, as {@link #unresolvedMethod} recorded it; after {@link #createUnresolvedMembers()}. */
    Method unresolvedMethodStub(String typeName, String signature) {
        return unresolvedMethodStubs.get(typeName + "#" + signature);
    }

    /** The stub of a field of an unresolved type, as {@link #unresolvedAttribute} recorded it; after {@link #createUnresolvedMembers()}. */
    Attribute unresolvedAttributeStub(String typeName, String name) {
        return unresolvedAttributeStubs.get(typeName + "." + name);
    }

    /** {@code name(Type, Type...)}: the signature of a method declaration binding. */
    static String signatureOf(IMethodBinding declaration) {
        ITypeBinding[] parameters = declaration.getParameterTypes();
        StringJoiner signature = new StringJoiner(", ", declaration.getName() + "(", ")");
        for (int i = 0; i < parameters.length; i++) {
            boolean varargs = declaration.isVarargs() && i == parameters.length - 1;
            signature.add(varargs ? written(parameters[i].getComponentType()) + "..." : written(parameters[i]));
        }
        return signature.toString();
    }

    /** A type as Java writes it with simple names: {@code Map<String, List<T>>}, {@code int[]}, {@code ? extends A}. */
    static String written(ITypeBinding type) {
        if (type.isArray()) {
            return written(type.getElementType()) + "[]".repeat(type.getDimensions());
        }
        if (type.isParameterizedType()) {
            StringJoiner arguments = new StringJoiner(", ", type.getTypeDeclaration().getName() + "<", ">");
            for (ITypeBinding argument : type.getTypeArguments()) {
                arguments.add(written(argument));
            }
            return arguments.toString();
        }
        if (type.isWildcardType()) {
            if (type.getBound() == null) { // designed value: unbounded wildcard
                return "?";
            }
            return (type.isUpperbound() ? "? extends " : "? super ") + written(type.getBound());
        }
        return type.getName();
    }
}
