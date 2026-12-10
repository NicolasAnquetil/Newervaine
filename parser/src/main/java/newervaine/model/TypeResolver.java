package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.QualifiedName;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.ImportDeclaration;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.Modifier;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Enum;
import org.moosetechnology.model.famix.famixjavaentities.Exception;
import org.moosetechnology.model.famix.famixjavaentities.Interface;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.ParametricClass;
import org.moosetechnology.model.famix.famixjavaentities.ParametricInterface;
import org.moosetechnology.model.famix.famixjavaentities.PrimitiveType;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.TypeParameter;
import org.moosetechnology.model.famix.famixjavaentities.TBound;
import org.moosetechnology.model.famix.famixtraits.TParametricEntity;
import org.moosetechnology.model.famix.famixtraits.TWithAnnotationTypes;
import org.moosetechnology.model.famix.famixtraits.TWithTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;

/**
 * Purpose: the one place that turns a JDT type binding into a FamixJava type entity, declared or stub.
 * Collaborators: {@link FamixModel} (repository and packages); used by the AST visitors
 * ({@link TypeDeclarationVisitor}, {@link ReferencedTypesVisitor}); later slices ask it for the types of
 * methods, attributes and associations.
 * Invariants: one entity per type (docs/entities/Type.md): the lookup key is the binding key of the type
 * declaration (so {@code Box<Integer>} and {@code Box} are the same entity), shared by declared and stub types;
 * primitive types (including {@code void}) are keyed by name. A type from the analysed sources is declared (its
 * entity gets visibility and modifiers from the binding, its anchor from {@link TypeDeclarationVisitor});
 * any other is a stub: {@code isStub}, its real kind from the binding, its package nested and stub, no
 * visibility, no modifiers. A primitive type is a stub without container.
 * Unresolved types (recovered bindings, unreliable: no package, wrong key) are not
 * resolved from their binding: the visitors name them from the source and call {@link #unresolved} (stubs created by {@link #createUnresolvedTypes(TypeLookup)}).
 * A generic type (or method, see {@link MemberResolver}) gets its {@link TypeParameter}s with its entity: one per
 * type parameter binding (found by binding key), {@code typeContainer} and {@code genericEntity} the generic entity,
 * {@code isStub} iff it is, {@code upperBound} the first written bound ({@code Object} when unbounded, G27; the
 * metamodel has one bound only). An unresolved generic type ({@code Missing<A>}) gets positional parameters
 * {@code T1}, {@code T2}... (G24). Captures have no entity here; nor records, which are declared but not
 * represented (decision on #19); a type variable has no entity but its {@link #typeParameterOf}.
 * Main API: {@link #entityOf(ITypeBinding)} (the entity of a type that has one), {@link #reference(ITypeBinding)}
 * (makes sure the type, and the types it is built from, have their entity), {@link #typeParameterOf},
 * {@link #typeParametersOf}, {@link #objectEntity()}.
 */
public final class TypeResolver {

    private static final String THROWABLE = "java.lang.Throwable";

    private final FamixModel model;
    private final Map<String, Type> types = new HashMap<>();
    private final Map<String, UseKind> unresolvedKinds = new LinkedHashMap<>();
    private final Map<String, Type> unresolvedTypes = new HashMap<>();
    /**
     * The qualified names a type written with no binding may stand for, in the order Java looks them up, by
     * {@link Scope} of the unit and written name (the same simple name can be another type in another package or with
     * other imports).
     */
    private final Map<Scope, Map<String, List<String>>> bindinglessCandidates = new LinkedHashMap<>();
    /** The entity a written name with no binding turned out to be, by scope and written name. */
    private final Map<Scope, Map<String, Type>> bindinglessResolved = new HashMap<>();
    /** The names some use of which is plainly unresolved (not binding-less): their stub is made whatever else is found. */
    private final Set<String> plainlyUnresolved = new HashSet<>();
    private final Map<String, Integer> unresolvedArities = new HashMap<>();
    private final Map<String, TypeParameter> typeParameters = new HashMap<>();
    private final Map<TParametricEntity, List<TypeParameter>> typeParametersOfGeneric = new IdentityHashMap<>();
    private final Map<ASTNode, Type> anonymousTypes = new IdentityHashMap<>();
    private ITypeBinding object;

    public TypeResolver(FamixModel model) {
        this.model = model;
    }

    /**
     * Makes sure the type of this binding has its entity: the element type of an array, the declaration of
     * a parameterized type, its type arguments, the bound of a wildcard. Does nothing for bindings without entity.
     */
    public void reference(ITypeBinding binding) {
        if (binding.isArray()) {
            reference(binding.getElementType());
        } else if (binding.isWildcardType()) {
            if (binding.getBound() != null) { // an unbounded wildcard (designed value) has no bound
                reference(binding.getBound());
            }
        } else if (hasEntity(binding)) {
            for (ITypeBinding argument : binding.getTypeArguments()) {
                reference(argument);
            }
            entityOf(binding);
        }
    }

    /** What a use of an unresolved type implies about its kind (docs/traits/TCanBeStub.md), in increasing precedence. */
    public enum UseKind {
        /** {@code extends X} in a class, an import, and any other use: a Class. */
        CLASS,
        /** {@code implements X}: an Interface. */
        INTERFACE,
        /** {@code throws X}, {@code catch (X e)}, {@code throw new X()}: an Exception. */
        EXCEPTION,
        /** {@code @X}: an AnnotationType. */
        ANNOTATION
    }

    /**
     * Records a use of a type JDT could not resolve (absent from the classpath), known by the qualified name written
     * or imported in the source ({@code lib.Foo}), or by its simple name if nothing tells its package. The stubs are
     * created by {@link #createUnresolvedTypes(TypeLookup)}, once all the uses are known: the kind is the one of the use with the
     * highest precedence (Exception, then Interface, then Class), whatever the order of the uses.
     */
    public void unresolved(String qualifiedName, UseKind use) {
        unresolved(qualifiedName, use, 0);
    }

    /**
     * As {@link #unresolved(String, UseKind)}, for a use with type arguments ({@code Missing<A>}): the stub is generic,
     * with as many type parameters as the largest number of arguments written (G24).
     */
    public void unresolved(String qualifiedName, UseKind use, int arity) {
        plainlyUnresolved.add(qualifiedName);
        unresolvedUse(qualifiedName, use, arity);
    }

    private void unresolvedUse(String qualifiedName, UseKind use, int arity) {
        unresolvedKinds.merge(qualifiedName, use, (known, other) -> known.compareTo(other) >= 0 ? known : other);
        unresolvedArities.merge(qualifiedName, arity, Math::max);
    }

    /**
     * As {@link #unresolved(String, UseKind, int)}, for a type JDT gave no binding at all (written in a body it did not
     * resolve): it may exist, so the types it can stand for are remembered, in the order Java looks a name up through
     * the unit: as written when qualified (or imported by a single-type import: {@code qualifiedName} then is the
     * import); else a type of the package of the unit, one of an on-demand import, then {@code java.lang}.
     * {@link #createUnresolvedTypes(TypeLookup)} makes the stub only when none exists.
     */
    void unresolvedBindingless(String qualifiedName, UseKind use, int arity, CompilationUnit unit) {
        unresolvedUse(qualifiedName, use, arity);
        Scope scope = Scope.of(unit);
        Map<String, List<String>> inScope = bindinglessCandidates.computeIfAbsent(scope, key -> new LinkedHashMap<>());
        if (qualifiedName.contains(".")) {
            inScope.putIfAbsent(qualifiedName, List.of(qualifiedName));
            return;
        }
        List<String> candidates = new ArrayList<>();
        candidates.add(scope.packagePrefix() + qualifiedName);
        for (String imported : scope.onDemandImports()) {
            candidates.add(imported + "." + qualifiedName);
        }
        candidates.add("java.lang." + qualifiedName);
        inScope.putIfAbsent(qualifiedName, candidates);
    }

    /**
     * What a simple type name written in a unit may stand for: the unit's package (as a prefix, empty for the default
     * package) and its on-demand imports of types and packages ({@code import p.*;}), in source order. A value: units
     * with the same scope find the same type for a name, and it keeps no AST.
     */
    record Scope(String packagePrefix, List<String> onDemandImports) {

        static Scope of(CompilationUnit unit) {
            String unitPackage = unit.getPackage() == null ? "" : unit.getPackage().getName().getFullyQualifiedName() + ".";
            List<String> onDemand = new ArrayList<>();
            for (Object each : unit.imports()) {
                ImportDeclaration imported = (ImportDeclaration) each;
                if (imported.isOnDemand() && !imported.isStatic()) {
                    onDemand.add(imported.getName().getFullyQualifiedName());
                }
            }
            return new Scope(unitPackage, List.copyOf(onDemand));
        }
    }

    /**
     * Creates the stub of each unresolved type used; the package is nested and stub, without package no container.
     * A name JDT gave no binding that is a type for the compiler (found by {@code lookup}) is that type's entity, not a stub.
     */
    public void createUnresolvedTypes(TypeLookup lookup) {
        Set<String> wanted = new LinkedHashSet<>();
        bindinglessCandidates.values().forEach(inScope -> inScope.values().forEach(wanted::addAll));
        Map<String, ITypeBinding> found = wanted.isEmpty() ? Map.of() : lookup.find(wanted);
        Set<String> notFound = new HashSet<>(plainlyUnresolved); // the names that still need their stub
        bindinglessCandidates.forEach((scope, inScope) -> inScope.forEach((name, candidates) -> {
            ITypeBinding binding = candidates.stream().map(found::get).filter(each -> each != null).findFirst().orElse(null);
            if (binding == null) { // designed value: the name is no type for the compiler either
                notFound.add(name);
            } else {
                bindinglessResolved.computeIfAbsent(scope, key -> new HashMap<>()).put(name, entityOf(binding));
            }
        }));
        unresolvedKinds.keySet().removeIf(name -> !notFound.contains(name));
        unresolvedArities.keySet().removeIf(name -> !notFound.contains(name));
        unresolvedKinds.forEach(this::createUnresolved);
        unresolvedKinds.clear();
        unresolvedArities.clear();
    }

    private void createUnresolved(String qualifiedName, UseKind kind) {
        int arity = unresolvedArities.get(qualifiedName);
        Type created = switch (kind) { // an Exception is never generic (JLS 8.1.2), nor an AnnotationType
            case ANNOTATION -> new AnnotationType();
            case INTERFACE -> arity > 0 ? new ParametricInterface() : new Interface();
            case CLASS -> arity > 0 ? new ParametricClass() : new Class();
            case EXCEPTION -> new Exception();
        };
        int lastDot = qualifiedName.lastIndexOf('.');
        created.setName(qualifiedName.substring(lastDot + 1));
        created.setIsStub(true);
        if (lastDot >= 0) {
            Package aPackage = model.stubPackageNamed(qualifiedName.substring(0, lastDot));
            if (created instanceof AnnotationType annotationType) {
                annotationType.setParentPackage(aPackage);
                annotationType.setAnnotationTypesContainer(aPackage);
            } else if (created instanceof Interface anInterface) {
                anInterface.setParentPackage(aPackage);
            } else {
                ((Class) created).setParentPackage(aPackage);
            }
            created.setTypeContainer(aPackage);
        }
        unresolvedTypes.put(qualifiedName, created);
        model.repository().add(created);
        if (created instanceof TParametricEntity generic) {
            List<TypeParameter> parameters = new ArrayList<>();
            for (int i = 1; i <= arity; i++) {
                TypeParameter parameter = typeParameter("T" + i, generic, true);
                parameter.setUpperBound(objectEntity());
                parameters.add(parameter);
            }
            typeParametersOfGeneric.put(generic, parameters);
        }
    }

    /** Remembers {@code java.lang.Object}, the implicit bound of a type parameter; to call for each unit. */
    void knowObject(ITypeBinding binding) {
        object = binding;
    }

    /** The stub of {@code java.lang.Object}. */
    Type objectEntity() {
        return entityOf(object);
    }

    /**
     * The TypeParameter of a type variable binding; its generic entity must exist (use {@link #entityOf} or
     * {@code MemberResolver.method} on the declaring class or method first).
     */
    TypeParameter typeParameterOf(ITypeBinding variable) {
        TypeParameter parameter = typeParameters.get(variable.getKey());
        if (parameter == null) {
            throw new IllegalStateException("no TypeParameter for " + variable.getKey());
        }
        return parameter;
    }

    /** The TypeParameters of a generic entity, in declaration order. */
    List<TypeParameter> typeParametersOf(TParametricEntity generic) {
        return typeParametersOfGeneric.get(generic);
    }

    /**
     * Creates the TypeParameters of a generic type or method just created: name, generic entity, container, stub
     * state, then the upper bounds (a bound can name a parameter of the same list).
     */
    void declareTypeParameters(TParametricEntity generic, ITypeBinding[] bindings, boolean stub) {
        List<TypeParameter> parameters = new ArrayList<>();
        for (ITypeBinding each : bindings) {
            TypeParameter parameter = typeParameter(each.getName(), generic, stub);
            typeParameters.put(each.getKey(), parameter);
            parameters.add(parameter);
        }
        typeParametersOfGeneric.put(generic, parameters);
        for (int i = 0; i < bindings.length; i++) {
            ITypeBinding[] bounds = bindings[i].getTypeBounds();
            if (bounds.length == 0) {
                parameters.get(i).setUpperBound(objectEntity());
            } else if (bounds[0].isTypeVariable()) {
                parameters.get(i).setUpperBound(typeParameterOf(bounds[0]));
            } else if (hasEntity(bounds[0])) { // an unresolved bound is set by the visitor, from the source
                parameters.get(i).setUpperBound((TBound) entityOf(bounds[0]));
            }
        }
    }

    private TypeParameter typeParameter(String name, TParametricEntity generic, boolean stub) {
        TypeParameter parameter = new TypeParameter();
        parameter.setName(name);
        parameter.setGenericEntity(generic);
        parameter.setTypeContainer((TWithTypes) generic);
        parameter.setIsStub(stub);
        model.repository().add(parameter);
        return parameter;
    }

    /** The stub of an unresolved type, by the name {@link #unresolved} knows it; after {@link #createUnresolvedTypes(TypeLookup)}. */
    Type unresolvedType(String qualifiedName) {
        return unresolvedTypes.get(qualifiedName);
    }

    /** As {@link #unresolvedType(String)}, for a type written with no binding in a unit of this scope: it may be a type that exists. */
    Type bindinglessType(String name, Scope scope) {
        Type resolved = bindinglessResolved.getOrDefault(scope, Map.of()).get(name);
        return resolved != null ? resolved : unresolvedTypes.get(name); // designed value: the stub if the name is no type
    }

    /**
     * The entity of a declared type, or of an anonymous class: the one thing the visitors ask for a declaration node.
     * An anonymous class is found by its node: its entity comes from its binding, or, when JDT gives none (the diamond
     * of an unresolved type, a lambda body whose target type does not resolve), is built from the declaration.
     */
    Type declaredOf(ASTNode declaration) {
        if (declaration instanceof AnonymousClassDeclaration anonymous) {
            return anonymousTypes.computeIfAbsent(anonymous, this::anonymousEntity);
        }
        return entityOf(((AbstractTypeDeclaration) declaration).resolveBinding());
    }

    private Type anonymousEntity(ASTNode node) {
        AnonymousClassDeclaration declaration = (AnonymousClassDeclaration) node;
        if (declaration.resolveBinding() != null) {
            return entityOf(declaration.resolveBinding());
        }
        // no binding, so the class is created by an expression of an unresolved type: `_Anonymous(Written)`, a Class
        Class created = new Class();
        created.setName("_Anonymous(" + ReferencedTypesVisitor.writtenSupertype(((ClassInstanceCreation) declaration.getParent()).getType()) + ")");
        model.repository().add(created);
        return created;
    }

    /**
     * Makes sure the primitive type written has its entity. JDT gives no binding to the types written in the body of
     * an anonymous class it did not resolve ({@link #declaredOf}); a primitive type is then known by its name.
     */
    void referencePrimitive(org.eclipse.jdt.core.dom.PrimitiveType written) {
        ITypeBinding binding = written.resolveBinding();
        if (binding != null) {
            reference(binding);
            return;
        }
        String name = written.getPrimitiveTypeCode().toString();
        types.computeIfAbsent(name, key -> {
            PrimitiveType created = new PrimitiveType();
            created.setName(name);
            created.setIsStub(true);
            model.repository().add(created);
            return created;
        });
    }

    /** References the superclass of an anonymous class; the written type of one with no binding is referenced by name elsewhere. */
    void referenceSuperclassOf(AnonymousClassDeclaration node) {
        if (node.resolveBinding() != null) { // designed value: none when JDT could not resolve the creation
            reference(node.resolveBinding().getSuperclass());
        }
    }

    /** The entity of a type that has one (not a type variable, capture, array or wildcard), created if needed. */
    public Type entityOf(ITypeBinding binding) {
        ITypeBinding declaration = binding.getTypeDeclaration();
        String key = declaration.isPrimitive() ? declaration.getName() : declaration.getKey();
        Type existing = types.get(key);
        if (existing != null) {
            return existing;
        }
        Type created = declaration.isPrimitive() ? primitive(declaration) : create(declaration);
        types.put(key, created);
        model.repository().add(created);
        if (created instanceof TParametricEntity generic) {
            declareTypeParameters(generic, declaration.getTypeParameters(), !declaration.isFromSource());
        }
        return created;
    }

    static boolean hasEntity(ITypeBinding binding) {
        return !binding.isTypeVariable() && !binding.isCapture() && !binding.isNullType() && !inRecord(binding)
                && !binding.getTypeDeclaration().isRecovered();
    }

    /**
     * True for a type JDT could not resolve (absent from the classpath). {@code List<lib.Missing>} is recovered too, but
     * its declaration is the real {@code List}: that is a resolved type with an unresolved argument.
     */
    static boolean isUnresolved(ITypeBinding binding) {
        return binding.isRecovered() && binding.getTypeDeclaration().isRecovered();
    }

    /** A record, or a type nested in one, is declared but not represented: the metamodel has no Record (decision on #19). */
    private static boolean inRecord(ITypeBinding binding) {
        for (ITypeBinding type = binding; type != null; type = type.getDeclaringClass()) {
            if (type.isRecord() && type.isFromSource()) {
                return true;
            }
        }
        return false;
    }

    private static PrimitiveType primitive(ITypeBinding binding) {
        PrimitiveType type = new PrimitiveType();
        type.setName(binding.getName());
        type.setIsStub(true);
        return type;
    }

    private Type create(ITypeBinding binding) {
        Type type = newEntity(binding);
        type.setName(nameOf(binding));
        if (!binding.isFromSource()) {
            type.setIsStub(true);
        }
        setContainer(type, binding);
        if (binding.isFromSource() && !binding.isAnonymous()) {
            setVisibilityAndModifiers(type, binding);
        }
        return type;
    }

    /** The kind of the type: its real kind from the binding. */
    private Type newEntity(ITypeBinding binding) {
        if (binding.isAnonymous()) {
            return new Class(); // checked first: JDT says isEnum() for the body of an enum constant
        }
        if (binding.isAnnotation()) {
            return new AnnotationType();
        }
        if (binding.isInterface()) {
            return binding.isGenericType() ? new ParametricInterface() : new Interface();
        }
        if (binding.isEnum()) {
            return new Enum();
        }
        if (isThrowable(binding)) {
            return new Exception();
        }
        return binding.isGenericType() ? new ParametricClass() : new Class();
    }

    /** A class that is {@code java.lang.Throwable} or whose superclass chain reaches it (docs/entities/Exception.md). */
    private static boolean isThrowable(ITypeBinding binding) {
        for (ITypeBinding type = binding; type != null; type = type.getSuperclass()) {
            if (THROWABLE.equals(type.getQualifiedName())) {
                return true;
            }
        }
        return false;
    }

    /** {@code _Anonymous(Super)} for an anonymous class (decision on #18), the simple name otherwise. */
    private static String nameOf(ITypeBinding binding) {
        if (!binding.isAnonymous()) {
            return binding.getName();
        }
        ITypeBinding[] interfaces = binding.getInterfaces();
        ITypeBinding supertype = interfaces.length > 0 ? interfaces[0] : binding.getSuperclass();
        return "_Anonymous(" + supertype.getTypeDeclaration().getName() + ")";
    }

    private void setContainer(Type type, ITypeBinding binding) {
        if (binding.isMember()) {
            setTypeContainer(type, entityOf(binding.getDeclaringClass()));
        } else if (!binding.isLocal()) {
            setPackage(type, binding);
        }
        // a local or anonymous class (isLocal) gets its container, the enclosing method or <Initializer>
        // (docs/entities/Class.md, decision on #18), from MemberDeclarationVisitor
    }

    /** Top-level type: both parentPackage and typeContainer are the package (decision on #18). */
    private void setPackage(Type type, ITypeBinding binding) {
        Package aPackage = packageOf(binding);
        if (type instanceof AnnotationType annotationType) {
            annotationType.setParentPackage(aPackage);
            annotationType.setAnnotationTypesContainer(aPackage);
        } else if (type instanceof Enum) {
            // an Enum has no parentPackage: its container is typeContainer only
            ((Enum) type).setTypeContainer(aPackage);
        } else if (type instanceof Interface anInterface) {
            anInterface.setParentPackage(aPackage);
            anInterface.setTypeContainer(aPackage);
        } else {
            Class aClass =
                    (Class) type;
            aClass.setParentPackage(aPackage);
            aClass.setTypeContainer(aPackage);
        }
    }

    private Package packageOf(ITypeBinding binding) {
        if (binding.getPackage().isUnnamed()) {
            return model.defaultPackage();
        }
        String name = binding.getPackage().getName();
        return binding.isFromSource() ? model.packageNamed(name) : model.stubPackageNamed(name);
    }

    /** Member type: its container is the enclosing type. */
    private static void setTypeContainer(Type type, Type enclosing) {
        if (type instanceof AnnotationType annotationType) {
            annotationType.setAnnotationTypesContainer((TWithAnnotationTypes) enclosing);
        } else {
            ((TWithTypes) enclosing).addTypes(type);
        }
    }

    private static void setVisibilityAndModifiers(Type type, ITypeBinding binding) {
        int modifiers = binding.getModifiers();
        String visibility = visibilityOf(modifiers);
        if (type instanceof AnnotationType annotationType) {
            annotationType.setVisibility(visibility);
        } else if (type instanceof Enum anEnum) {
            anEnum.setVisibility(visibility); // no isAbstract, isFinal nor isClassSide on an Enum
        } else if (type instanceof Interface anInterface) {
            anInterface.setVisibility(visibility);
            anInterface.setIsFinal(Modifier.isFinal(modifiers));
            anInterface.setIsClassSide(Modifier.isStatic(modifiers)); // no isAbstract on an Interface
        } else {
            Class aClass =
                    (Class) type;
            aClass.setVisibility(visibility);
            aClass.setIsAbstract(Modifier.isAbstract(modifiers));
            aClass.setIsFinal(Modifier.isFinal(modifiers));
            aClass.setIsClassSide(Modifier.isStatic(modifiers));
        }
    }

    /**
     * The name of the type an import declaration names: the declaring type for a static import of a member
     * ({@code import static a.X.m;} is {@code a.X}), else the name itself, also for the invalid {@code import static X;}
     * (a simple name, no member: the name is taken as the type).
     */
    static Name importedTypeName(ImportDeclaration node) {
        return node.isStatic() && !node.isOnDemand() && node.getName() instanceof QualifiedName qualified
                ? qualified.getQualifier() : node.getName();
    }

    /** The name of an unresolved type as the source gives it: the matching single-type import, else as written. */
    static String writtenName(SimpleName name) {
        if (name.getLocationInParent() == QualifiedName.NAME_PROPERTY) {
            return name.getIdentifier();
        }
        return writtenName(name.getIdentifier(), (CompilationUnit) name.getRoot());
    }

    static String writtenName(String identifier, CompilationUnit unit) {
        for (Object each : unit.imports()) {
            ImportDeclaration imported = (ImportDeclaration) each;
            if (!imported.isStatic() && !imported.isOnDemand()) {
                // `import Name;` (no package: invalid source, JDT parses it) is a simple name, not a QualifiedName
                String importedName = imported.getName().getFullyQualifiedName();
                if (importedName.substring(importedName.lastIndexOf('.') + 1).equals(identifier)) {
                    return importedName;
                }
            }
        }
        return identifier;
    }

    /**
     * True if the name stands for a type JDT could not resolve ({@code Bar} in {@code Bar.go()}). JDT gives such a
     * name in an expression no binding at all, so it is taken for a type when its last identifier starts with an
     * upper case letter (Java naming convention), as {@code Imp} and {@code lib.Q}.
     */
    static boolean namesUnresolvedType(Expression expression) {
        if (!(expression instanceof Name name)) {
            return false;
        }
        IBinding binding = name.resolveBinding();
        if (binding == null) {
            String last = name instanceof QualifiedName qualified
                    ? qualified.getName().getIdentifier()
                    : ((SimpleName) name).getIdentifier();
            return Character.isUpperCase(last.charAt(0));
        }
        return binding instanceof ITypeBinding type && type.isRecovered();
    }

    /**
     * The name an unresolved type is known by ({@link TypeResolver#unresolved}) for the type of an expression: the
     * type name itself, or for a variable or other expression of unresolved type, the name written. JDT gives such a
     * type the package of the unit, ignoring imports: a name in the unit's package is taken as written
     * without package (so the import rule applies), another one as it is. Null if the expression has no unresolved
     * type.
     */
    static String unresolvedOwner(Expression expression) {
        if (namesUnresolvedType(expression)) {
            Name name = (Name) expression;
            return name instanceof SimpleName simple ? writtenName(simple) : name.getFullyQualifiedName();
        }
        ITypeBinding type = expression.resolveTypeBinding();
        if (type == null || !type.isRecovered()) { // designed value: resolved type, or no type at all
            return null;
        }
        CompilationUnit unit = (CompilationUnit) expression.getRoot();
        String simple = type.getErasure().getName();
        String unitPackage = unit.getPackage() == null ? "" : unit.getPackage().getName().getFullyQualifiedName() + ".";
        String qualified = type.getErasure().getQualifiedName();
        return qualified.equals(simple) || qualified.equals(unitPackage + simple)
                ? writtenName(simple, unit)
                : qualified;
    }

    /** {@code public}, {@code protected}, {@code private}, else {@code package}. */
    static String visibilityOf(int modifiers) {
        if (Modifier.isPublic(modifiers)) {
            return "public";
        }
        if (Modifier.isProtected(modifiers)) {
            return "protected";
        }
        if (Modifier.isPrivate(modifiers)) {
            return "private";
        }
        return "package";
    }
}
