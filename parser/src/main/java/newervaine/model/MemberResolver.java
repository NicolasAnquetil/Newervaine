package newervaine.model;

import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.Modifier;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute;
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
import java.util.Map;
import java.util.StringJoiner;

/**
 * Purpose: the one place that turns a JDT method or variable binding into a FamixJava member entity: Methods
 * (constructors included), Attributes, EnumValues, AnnotationTypeAttributes, Initializers, and the variables of a
 * behaviour (Parameters, LocalVariables, ImplicitVariables). Declared members and stubs (members of library types).
 * Collaborators: {@link FamixModel} (repository), {@link TypeResolver} (the entity of the owner type); used by
 * {@link MemberDeclarationVisitor} (declared members) and {@link ReferencedTypesVisitor} (stubs).
 * Invariants: one Method or field entity per binding key of its declaration (so every use of a library method
 * shares one stub); no default constructor (G17). A declared member gets its modifiers from its binding, plus
 * the implicit ones of interface members (public; fields static and final; a method without body abstract). A
 * stub has {@code isStub}, its {@code isClassSide} from the binding, and no other modifier nor visibility.
 * Signatures (docs/traits/THasSignature.md): simple type names, {@code ", "} separator, type variables by
 * name, type arguments, arrays and varargs written as in Java; a constructor is {@code X(...)}.
 * A generic method is a ParametricMethod (its TypeParameters come with the generics slice).
 * Main API: {@link #method(IMethodBinding)}, {@link #variable(IVariableBinding)},
 * {@link #annotationTypeAttribute(IMethodBinding)}, {@link #fieldInitializer(ITypeBinding, boolean)},
 * {@link #initializationBlock(ITypeBinding, boolean)}, {@link #parameter}, {@link #localVariable},
 * {@link #implicitVariable}.
 */
public final class MemberResolver {

    static final String INITIALIZER_NAME = "<Initializer>";

    private final FamixModel model;
    private final TypeResolver types;
    private final Map<String, Method> methods = new HashMap<>();
    private final Map<String, Variable> fields = new HashMap<>();
    private final Map<String, Initializer> fieldInitializers = new HashMap<>();

    public MemberResolver(FamixModel model, TypeResolver types) {
        this.model = model;
        this.types = types;
    }

    /** True if members of this type are stubs: a library type that has an entity. */
    static boolean hasStubMembers(ITypeBinding owner) {
        return !owner.isFromSource() && !owner.isRecovered() && !owner.isArray();
    }

    /** The Method (or constructor) of this binding, declared or stub, created if needed. */
    public Method method(IMethodBinding binding) {
        IMethodBinding declaration = binding.getMethodDeclaration();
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
        return created;
    }

    private static void setDeclaredModifiers(Method method, IMethodBinding declaration, ITypeBinding owner) {
        int modifiers = declaration.getModifiers();
        boolean inInterface = owner.isInterface();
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
        Variable existing = fields.get(declaration.getKey());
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
            created = attribute(declaration, owner, ownerEntity);
        }
        created.setName(declaration.getName());
        fields.put(declaration.getKey(), created);
        model.repository().add(created);
        return created;
    }

    private static Attribute attribute(IVariableBinding declaration, ITypeBinding owner, Type ownerEntity) {
        Attribute attribute = new Attribute();
        attribute.setParentType((TWithAttributes) ownerEntity);
        int modifiers = declaration.getModifiers();
        if (owner.isFromSource()) {
            if (owner.isInterface()) { // fields of an interface are implicitly public static final (G20)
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
        } else {
            attribute.setIsStub(true);
            attribute.setIsClassSide(Modifier.isStatic(modifiers));
        }
        return attribute;
    }

    /** The element of an annotation type declared by this method binding. */
    public AnnotationTypeAttribute annotationTypeAttribute(IMethodBinding binding) {
        AnnotationTypeAttribute attribute = new AnnotationTypeAttribute();
        attribute.setName(binding.getName());
        attribute.setParentType((TWithAttributes) types.entityOf(binding.getDeclaringClass()));
        model.repository().add(attribute);
        return attribute;
    }

    /**
     * The {@code <Initializer>} of the field initializers of a type (G16), static or instance, created on first
     * request: no anchor, no visibility; the caller asks only when there is such an initializer.
     */
    public Initializer fieldInitializer(ITypeBinding owner, boolean classSide) {
        return fieldInitializers.computeIfAbsent(owner.getTypeDeclaration().getKey() + classSide,
                key -> newInitializer(owner, classSide));
    }

    /** A new Initializer for one initialization block ({@code static { }} or {@code { }}) of a type. */
    public Initializer initializationBlock(ITypeBinding owner, boolean classSide) {
        Initializer block = newInitializer(owner, classSide);
        block.setIsInitializationBlock(true);
        return block;
    }

    private Initializer newInitializer(ITypeBinding owner, boolean classSide) {
        Initializer initializer = new Initializer();
        initializer.setName(INITIALIZER_NAME);
        initializer.setSignature(INITIALIZER_NAME + "()");
        initializer.setIsClassSide(classSide);
        initializer.setParentType((TWithMethods) types.entityOf(owner));
        model.repository().add(initializer);
        return initializer;
    }

    /** A Parameter of a method or constructor. */
    public Parameter parameter(String name, boolean isFinal, Method owner) {
        Parameter parameter = new Parameter();
        parameter.setName(name);
        parameter.setIsFinal(isFinal);
        parameter.setParentBehaviouralEntity((TWithParameters) owner);
        model.repository().add(parameter);
        return parameter;
    }

    /** A LocalVariable (catch and lambda parameters too) of the enclosing method or Initializer. */
    public LocalVariable localVariable(String name, boolean isFinal, Method owner) {
        LocalVariable variable = new LocalVariable();
        variable.setName(name);
        variable.setIsFinal(isFinal);
        variable.setParentBehaviouralEntity((TWithLocalVariables) owner);
        model.repository().add(variable);
        return variable;
    }

    /** The ImplicitVariable {@code this} or {@code super} of a method or Initializer. */
    public ImplicitVariable implicitVariable(String name, Method owner) {
        ImplicitVariable variable = new ImplicitVariable();
        variable.setName(name);
        variable.setParentBehaviouralEntity((TWithImplicitVariables) owner);
        model.repository().add(variable);
        return variable;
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
    private static String written(ITypeBinding type) {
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
