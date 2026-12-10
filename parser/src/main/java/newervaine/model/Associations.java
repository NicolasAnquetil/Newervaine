package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ArrayType;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ImportDeclaration;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.NameQualifiedType;
import org.eclipse.jdt.core.dom.ParameterizedType;
import org.eclipse.jdt.core.dom.QualifiedType;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.SimpleType;
import org.eclipse.jdt.core.dom.WildcardType;
import org.moosetechnology.model.famix.famixjavaentities.Access;
import org.moosetechnology.model.famix.famixjavaentities.Concretization;
import org.moosetechnology.model.famix.famixjavaentities.EntityTyping;
import org.moosetechnology.model.famix.famixjavaentities.Implementation;
import org.moosetechnology.model.famix.famixjavaentities.Import;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Inheritance;
import org.moosetechnology.model.famix.famixjavaentities.Invocation;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.ParametricEntityTyping;
import org.moosetechnology.model.famix.famixjavaentities.ParametricImplementation;
import org.moosetechnology.model.famix.famixjavaentities.ParametricInheritance;
import org.moosetechnology.model.famix.famixjavaentities.ParametricInvocation;
import org.moosetechnology.model.famix.famixjavaentities.ParametricReference;
import org.moosetechnology.model.famix.famixjavaentities.Reference;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.TypeParameter;
import org.moosetechnology.model.famix.famixtraits.TAccessible;
import org.moosetechnology.model.famix.famixtraits.TAssociation;
import org.moosetechnology.model.famix.famixjavaentities.TBound;
import org.moosetechnology.model.famix.famixtraits.TCanImplement;
import org.moosetechnology.model.famix.famixtraits.TImplementable;
import org.moosetechnology.model.famix.famixtraits.TImportable;
import org.moosetechnology.model.famix.famixtraits.TInvocationsReceiver;
import org.moosetechnology.model.famix.famixtraits.TParametricAssociation;
import org.moosetechnology.model.famix.famixtraits.TParametricEntity;
import org.moosetechnology.model.famix.famixtraits.TTypeArgument;
import org.moosetechnology.model.famix.famixtraits.TWithImports;
import org.moosetechnology.model.famix.famixtraits.TThrowable;
import org.moosetechnology.model.famix.famixtraits.TType;
import org.moosetechnology.model.famix.famixtraits.TTypedEntity;
import org.moosetechnology.model.famix.famixtraits.TWithInheritances;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Purpose: creates the associations of the model (Inheritance, Implementation, EntityTyping, Import, Access,
 * Invocation, Reference) and the exception relations of the methods, from the types and expressions as written in the
 * source.
 * Collaborators: {@link AssociationVisitor} calls it for each construct; {@link TypeResolver} gives the entity of a
 * type; {@link SourceAnchors} the anchor (the type as written); {@link ModelBuilder} owns the one instance and calls
 * {@link #createDeferred()} from {@code finish()}.
 * Parametric associations (docs/entities/Concretization.md): a use of a parameterized type ({@code Box<Integer>},
 * {@code new Box<>()}) gives the Parametric* variant of the association (Inheritance, Implementation, EntityTyping,
 * Reference), a call of a generic method the ParametricInvocation, to the generic entity, with one
 * {@link Concretization} per type parameter of the target: the type argument as written ({@link Argument}), or
 * inferred when nothing is written (diamond, inferred method type arguments: no anchor on the Concretization).
 * Invariants: an association whose target is an unresolved type (absent from the classpath) cannot be created before
 * {@link TypeResolver#createUnresolvedTypes(TypeLookup)}, which needs all the uses: it is kept and created by
 * {@link #createDeferred()}. A raw use ({@code List}), the implicit superclass ({@code Enum<E>}: nothing is
 * written) and a static call on a generic class give the plain association. An array type is typed by its
 * element type (the metamodel has no array entity). A type variable is its TypeParameter; a type with no entity (type of a record)
 * gives no association. No {@code previous} / {@code next}. An Access,
 * Invocation or Reference is created only when its target exists as an entity: a variable or method that has none (an
 * array {@code length}, the default constructor, a member of a record) gives no association; the stubs of the
 * members of an unresolved type are looked up at the end of the run, like the unresolved types. An anchor is made when
 * the association is, never for one that is not created, and only when the associations are anchored
 * ({@code --anchor assoc}, the default): with {@code --anchor entity} no association has an anchor, none is made.
 * Main API: {@link #access}, {@link #invocation}, {@link #reference}, {@link #unresolvedAccess},
 * {@link #unresolvedInvocation}, {@link #inheritance}, {@link #implementation}, {@link #typing}, {@link #importing}, {@link #declaredException}, {@link #caughtException},
 * {@link #thrownException}, {@link #createDeferred()}.
 */
final class Associations {

    private final FamixModel model;
    private final TypeResolver types;
    private final MemberResolver members;
    private final List<Runnable> deferred = new ArrayList<>();
    /** True once the stubs of the unresolved types exist: what would wait for them runs at once. */
    private boolean stubsExist;
    /** Whether the associations get a source anchor ({@code --anchor assoc}). */
    private final boolean anchored;

    Associations(FamixModel model, TypeResolver types, MemberResolver members, boolean anchored) {
        this.model = model;
        this.types = types;
        this.members = members;
        this.anchored = anchored;
    }

    /**
     * Gives the association its anchor when the associations are anchored. A supplier: the anchor is added to the
     * repository when made, so it is made only when it is used.
     */
    private void anchor(TAssociation association, Supplier<IndexedFileAnchor> anchor) {
        if (anchored) {
            association.setSourceAnchor(anchor.get());
        }
    }

    /**
     * The Access of a behaviour to a variable, anchored on the name of the variable at its use. A read has
     * {@code isWrite} false (an unset one would mean unknown, docs/entities/Access.md); a compound assignment or an
     * increment is one write Access (the metamodel cannot mark both).
     */
    void access(Method accessor, TAccessible variable, Supplier<IndexedFileAnchor> anchor, boolean isWrite) {
        Access access = new Access();
        access.setAccessor(accessor);
        access.addCandidates(variable);
        access.setIsWrite(isWrite);
        anchor(access, anchor);
        model.repository().add(access);
    }

    /** The Access to the stub of a field of an unresolved type ({@code x.field}, {@code Bar.CONST}), made at the end of the run. */
    void unresolvedAccess(Method accessor, String owner, String field, Supplier<IndexedFileAnchor> anchor,
            boolean isWrite) {
        deferred.add(() -> access(accessor, members.unresolvedAttributeStub(owner, field), anchor, isWrite));
    }

    /**
     * The Invocation of a method (or constructor), the one candidate. The receiver is the one written; none for a
     * call without receiver ({@code m()}) and for a constructor call.
     * @param receiver the variable or type the message is sent to, null when none is written
     */
    void invocation(Method sender, TInvocationsReceiver receiver, Method candidate, Supplier<IndexedFileAnchor> anchor) {
        invocation(sender, receiver, candidate, anchor, List.of(), null);
    }

    /**
     * The Invocation of a generic method, with the type arguments written or inferred
     * ({@link #methodArguments}): a ParametricInvocation with one Concretization per type parameter of the method;
     * a plain Invocation when there is none.
     */
    void invocation(Method sender, TInvocationsReceiver receiver, Method candidate, Supplier<IndexedFileAnchor> anchor,
            List<Argument> arguments, SourceAnchors anchors) {
        boolean parametric = isParametric(candidate, arguments);
        Invocation invocation = parametric ? new ParametricInvocation() : new Invocation();
        invocation.setSender(sender);
        if (receiver != null) { // designed value: no receiver for m() and new X()
            invocation.setReceiver(receiver);
        }
        invocation.setSignature(candidate.getSignature());
        invocation.addCandidates(candidate);
        anchor(invocation, anchor);
        model.repository().add(invocation);
        if (parametric) {
            concretizations((ParametricInvocation) invocation, candidate, arguments, anchors);
        }
    }

    /**
     * The type arguments of a call of a generic method: the ones written ({@code Util.<String>m()}), else the ones the
     * compiler inferred, one per type parameter of the method. Empty (so a plain Invocation) when the method is not
     * generic, or when an inferred argument cannot be resolved (a capture, an intersection, an unresolved type).
     */
    List<Argument> methodArguments(IMethodBinding method, List<?> written) {
        if (!MemberResolver.declarationOf(method).isGenericMethod()) {
            return List.of();
        }
        List<Argument> arguments = new ArrayList<>();
        if (!written.isEmpty()) {
            for (Object each : written) {
                arguments.add(new Argument(((org.eclipse.jdt.core.dom.Type) each).resolveBinding(),
                        (org.eclipse.jdt.core.dom.Type) each));
            }
        } else if (method.isParameterizedMethod()) {
            for (ITypeBinding each : method.getTypeArguments()) {
                if (each.isCapture() || each.isWildcardType() || each.isIntersectionType() || each.isRecovered()) {
                    return List.of();
                }
                arguments.add(new Argument(each, null));
            }
        }
        return arguments;
    }

    /**
     * The Invocation of a method of an unresolved type, made at the end of the run: the candidate is the stub the
     * use made ({@link MemberResolver#unresolvedMethod}), the signature its own (name and argument types at the call
     * site).
     * @param receiver the receiver, a supplier because the stub of an unresolved type exists only at the end; null
     *     when none is written
     */
    void unresolvedInvocation(Method sender, Supplier<TInvocationsReceiver> receiver, String owner, String signature,
            Supplier<IndexedFileAnchor> anchor) {
        deferred.add(() -> invocation(sender, receiver == null ? null : receiver.get(),
                members.unresolvedMethodStub(owner, signature), anchor));
    }

    /** The Reference of a behaviour to the type written (as a creation or a class literal), anchored on it. */
    void reference(Method referencer, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> reference(referencer, entity, () -> anchors.ofNode(written), argumentsOf(written),
                anchors));
    }

    /**
     * The Reference of a behaviour to the type a name stands for, used as an expression ({@code Foo.m()},
     * {@code Foo.CONST}), anchored on the name as written. A name JDT could not resolve is the stub of the
     * unresolved type, found at the end of the run.
     */
    void reference(Method referencer, Name named, SourceAnchors anchors) {
        if (named.resolveBinding() instanceof ITypeBinding type && !type.isRecovered()) {
            target(type, entity -> reference(referencer, entity, () -> anchors.ofNode(named), List.of(), anchors));
        } else {
            String owner = TypeResolver.unresolvedOwner(named);
            types.unresolved(owner, TypeResolver.UseKind.CLASS);
            deferred.add(() -> reference(referencer, types.unresolvedType(owner), () -> anchors.ofNode(named), List.of(),
                    anchors));
        }
    }

    private void reference(Method referencer, Type referred, Supplier<IndexedFileAnchor> anchor,
            List<Argument> arguments, SourceAnchors anchors) {
        boolean parametric = isParametric(referred, arguments);
        Reference reference = parametric ? new ParametricReference() : new Reference();
        reference.setReferencer(referencer);
        reference.setReferredEntity(referred);
        anchor(reference, anchor);
        model.repository().add(reference);
        if (parametric) {
            concretizations((ParametricReference) reference, referred, arguments, anchors);
        }
    }

    /** Creates what waited for the stubs of the unresolved types; to call after {@link TypeResolver#createUnresolvedTypes(TypeLookup)}. */
    void createDeferred() {
        stubsExist = true;
        for (int i = 0; i < deferred.size(); i++) { // what runs may add more (an argument of a deferred association)
            deferred.get(i).run();
        }
        deferred.clear();
    }

    /** Runs the action after the stubs of the unresolved types exist: at once if they already do. */
    void defer(Runnable action) {
        if (stubsExist) {
            action.run();
        } else {
            deferred.add(action);
        }
    }

    /**
     * The upper bound of a type parameter whose first bound does not resolve ({@code T extends Missing}): the stub of
     * the unresolved type, named from the source. A resolved bound is set when the TypeParameter is made.
     */
    void unresolvedBound(TypeParameter parameter, org.eclipse.jdt.core.dom.Type bound) {
        ITypeBinding binding = bound.resolveBinding();
        if (binding != null && TypeResolver.isUnresolved(binding)) { // designed value: null when JDT could not resolve it at all
            String name = unresolvedName(bound);
            defer(() -> parameter.setUpperBound((TBound) types.unresolvedType(name)));
        }
    }

    /**
     * A type argument of a parameterized use: its binding, and the node that writes it (null when nothing is written:
     * a diamond, an inferred method type argument).
     */
    record Argument(ITypeBinding binding, org.eclipse.jdt.core.dom.Type node) { }

    /**
     * The type arguments of a use of a parameterized type: the ones written, else (diamond, {@code var}) the ones of its
     * binding; none for a raw or a plain type. An array is its element type.
     */
    private static List<Argument> argumentsOf(org.eclipse.jdt.core.dom.Type written) {
        org.eclipse.jdt.core.dom.Type element = written instanceof ArrayType array ? array.getElementType() : written;
        if (element instanceof ParameterizedType parameterized && !parameterized.typeArguments().isEmpty()) {
            List<Argument> arguments = new ArrayList<>();
            for (Object each : parameterized.typeArguments()) {
                org.eclipse.jdt.core.dom.Type node = (org.eclipse.jdt.core.dom.Type) each;
                arguments.add(new Argument(node.resolveBinding(), node));
            }
            return arguments;
        }
        ITypeBinding binding = written.resolveBinding();
        return binding == null ? List.of() : argumentsOf(binding);
    }

    /** The arguments of an inferred parameterized type, none written. */
    private static List<Argument> argumentsOf(ITypeBinding binding) {
        ITypeBinding element = binding.isArray() ? binding.getElementType() : binding;
        List<Argument> arguments = new ArrayList<>();
        if (element.isParameterizedType()) {
            for (ITypeBinding each : element.getTypeArguments()) {
                arguments.add(new Argument(each, null));
            }
        }
        return arguments;
    }

    /**
     * One Concretization per type parameter of the generic target: the type parameter, the type argument, anchored on
     * the argument as written. A nested argument ({@code Map<String, List<Integer>>}) is the generic type, and a second
     * ParametricEntityTyping to it, anchored on the argument, carries its own Concretizations (docs/entities/Concretization.md).
     * That typing has no {@code typedEntity}: the entity is typed by the outer association (a typed entity has one
     * typing), and the page does not say more.
     */
    private void concretizations(TParametricAssociation association, Object generic, List<Argument> arguments,
            SourceAnchors anchors) {
        List<TypeParameter> parameters = types.typeParametersOf((TParametricEntity) generic);
        for (int i = 0; i < parameters.size(); i++) { // isParametric made sure: one argument per type parameter
            TypeParameter parameter = parameters.get(i);
            Argument argument = arguments.get(i);
            argument(argument, anchors, entity -> {
                Concretization concretization = new Concretization();
                concretization.setTriggeringAssociation(association);
                concretization.setTypeParameter(parameter);
                concretization.setTypeArgument((TTypeArgument) entity);
                if (argument.node() != null) { // designed value: an inferred argument is not written
                    anchor(concretization, () -> anchors.ofNode(argument.node()));
                }
                model.repository().add(concretization);
            });
        }
    }

    /**
     * True if a use of this target with these arguments is parametric: the target is generic and every one of its type
     * parameters has an argument with an entity. Otherwise the association is plain, with no Concretization: the
     * invariant is one Concretization per type parameter, never fewer (an argument of a record type, an argument that
     * does not resolve, a count that differs: invalid source).
     */
    private boolean isParametric(Object target, List<Argument> arguments) {
        return !arguments.isEmpty() && target instanceof TParametricEntity generic
                && arguments.size() == types.typeParametersOf(generic).size()
                && arguments.stream().allMatch(Associations::hasEntity);
    }

    /**
     * The argument stripped of what has no entity of its own: a capture is its wildcard, a wildcard its bound, an array
     * its element type (as typings do). A bare wildcard stays (it stands for {@code Object}). Null without binding.
     */
    private static Argument reduced(Argument argument) {
        ITypeBinding binding = argument.binding();
        org.eclipse.jdt.core.dom.Type node = argument.node();
        while (binding != null) {
            if (binding.isCapture()) {
                binding = binding.getWildcard();
            } else if (binding.isWildcardType() && binding.getBound() != null) {
                node = node instanceof WildcardType wildcard ? wildcard.getBound() : null;
                binding = binding.getBound();
            } else if (binding.isArray()) {
                node = node instanceof ArrayType array ? array.getElementType() : null;
                binding = binding.getElementType();
            } else {
                return new Argument(binding, node);
            }
        }
        return null;
    }

    /** True if the argument stands for a type: a type variable, {@code Object} for {@code ?}, a type with an entity. */
    private static boolean hasEntity(Argument argument) {
        Argument reduced = reduced(argument);
        if (reduced == null) {
            return false;
        }
        ITypeBinding binding = reduced.binding();
        if (binding.isWildcardType() || binding.isTypeVariable()) {
            return true;
        }
        // an unresolved type is named from the source, so only when written
        return TypeResolver.isUnresolved(binding) ? reduced.node() != null : TypeResolver.hasEntity(binding);
    }

    /**
     * Gives the action the type that stands for an argument that {@link #hasEntity(Argument)}: a type variable is its
     * TypeParameter, a wildcard its bound ({@code Object} for {@code ?}), an array its element type, the others their
     * entity; an unresolved type once its stub exists. A nested parameterized argument also gets its
     * ParametricEntityTyping (see {@link #concretizations}).
     */
    private void argument(Argument argument, SourceAnchors anchors, Consumer<Type> action) {
        Argument reduced = reduced(argument);
        ITypeBinding binding = reduced.binding();
        if (binding.isWildcardType()) {
            action.accept(types.objectEntity());
        } else if (binding.isTypeVariable()) {
            action.accept(typeParameter(binding));
        } else if (TypeResolver.isUnresolved(binding)) {
            String name = unresolvedName(reduced.node());
            defer(() -> nested(types.unresolvedType(name), reduced, anchors, action));
        } else {
            nested(types.entityOf(binding), reduced, anchors, action);
        }
    }

    /**
     * The action on the entity of a type argument; when the argument is itself a parameterized type written in the
     * source, also its ParametricEntityTyping. An inferred argument (diamond, {@code var}, inferred method argument)
     * has none: nothing is written to anchor it.
     */
    private void nested(Type entity, Argument argument, SourceAnchors anchors, Consumer<Type> action) {
        action.accept(entity);
        if (argument.node() == null) {
            return;
        }
        List<Argument> inner = argumentsOf(argument.node());
        if (isParametric(entity, inner)) {
            ParametricEntityTyping typing = new ParametricEntityTyping();
            typing.setDeclaredType((TType) entity);
            anchor(typing, () -> anchors.ofNode(argument.node()));
            model.repository().add(typing);
            concretizations(typing, entity, inner, anchors);
        }
    }

    /** The Inheritance of a type to its (implicit) superclass: nothing in the source is its text, no anchor. */
    void inheritance(Type subclass, ITypeBinding superclass) {
        target(superclass, entity -> inheritance(subclass, entity, null, null));
    }

    /** The Inheritance of a type to the type written after {@code extends} (or {@code new}). */
    void inheritance(Type subclass, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> inheritance(subclass, entity, written, anchors));
    }

    private void inheritance(Type subclass, Type superclass, org.eclipse.jdt.core.dom.Type written,
            SourceAnchors anchors) {
        if (!(superclass instanceof TWithInheritances inherited)) {
            // only invalid source: an unresolved name used as an exception and as a superclass has an Exception stub
            // (a Class), which is fine; anything else here is a kind that cannot be extended
            report(written, anchors, "cannot extend " + superclass.getName() + ": no Inheritance");
            return;
        }
        List<Argument> arguments = written == null ? List.of() : argumentsOf(written);
        boolean parametric = isParametric(superclass, arguments);
        Inheritance inheritance = parametric ? new ParametricInheritance() : new Inheritance();
        inheritance.setSubclass((TWithInheritances) subclass);
        inheritance.setSuperclass(inherited);
        anchor(inheritance, written, anchors);
        model.repository().add(inheritance);
        if (parametric) {
            concretizations((ParametricInheritance) inheritance, superclass, arguments, anchors);
        }
    }

    /** The Implementation of an interface by a class, anchored on the interface as written. */
    void implementation(Type implementingClass, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> {
            if (!(entity instanceof TImplementable implemented)) {
                report(written, anchors, "cannot implement " + entity.getName() + ": not an interface, no Implementation");
                return;
            }
            List<Argument> arguments = argumentsOf(written);
            boolean parametric = isParametric(entity, arguments);
            Implementation implementation = parametric ? new ParametricImplementation() : new Implementation();
            implementation.setImplementingClass((TCanImplement) implementingClass);
            implementation.setMyInterface(implemented);
            anchor(implementation, () -> anchors.ofNode(written));
            model.repository().add(implementation);
            if (parametric) {
                concretizations((ParametricImplementation) implementation, entity, arguments, anchors);
            }
        });
    }

    /** The EntityTyping of a variable or of a method (its return type) to the type as written, which anchors it. */
    void typing(TTypedEntity typedEntity, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        typing(typedEntity, written, written, anchors);
    }

    /** As {@link #typing(TTypedEntity, org.eclipse.jdt.core.dom.Type, SourceAnchors)}, anchored on another node ({@code var}). */
    void typing(TTypedEntity typedEntity, org.eclipse.jdt.core.dom.Type target, ASTNode anchored,
            SourceAnchors anchors) {
        target(target, entity -> typing(typedEntity, entity, () -> anchors.ofNode(anchored), argumentsOf(target), anchors));
    }

    /**
     * The EntityTyping to the type the compiler inferred ({@code var}, an implicitly typed lambda parameter), anchored
     * on {@code anchored}. No typing when there is no binding or it is recovered (an unresolved type is never taken
     * from a recovered binding).
     */
    void typing(TTypedEntity typedEntity, ITypeBinding inferred, ASTNode anchored, SourceAnchors anchors) {
        if (inferred == null) { // designed value: JDT could not infer a type
            return;
        }
        target(inferred, entity -> typing(typedEntity, entity, () -> anchors.ofNode(anchored), argumentsOf(inferred), anchors));
    }

    /** The EntityTyping of an EnumValue to its enum: nothing is written, no anchor. */
    void typing(TTypedEntity typedEntity, Type declaredType) {
        typing(typedEntity, declaredType, null, List.of(), null);
    }

    private void typing(TTypedEntity typedEntity, Type declaredType, Supplier<IndexedFileAnchor> anchor,
            List<Argument> arguments, SourceAnchors anchors) {
        boolean parametric = isParametric(declaredType, arguments);
        EntityTyping typing = parametric ? new ParametricEntityTyping() : new EntityTyping();
        typing.setTypedEntity(typedEntity);
        typing.setDeclaredType((TType) declaredType);
        if (anchor != null) { // designed value: the typing of an EnumValue has no anchor
            anchor(typing, anchor);
        }
        model.repository().add(typing);
        if (parametric) {
            concretizations((ParametricEntityTyping) typing, declaredType, arguments, anchors);
        }
    }

    /**
     * One Import per top-level type of the file for this import declaration, anchored on the whole declaration. The
     * imported entity is the type the declaration names: the imported type; for {@code import p.*;} the Package
     * {@code p}; for a static import ({@code import static X.m;}, {@code import static X.*;}) the type {@code X}
     * (the metamodel cannot point to the members: an Attribute is not importable, and a method name stands for all
     * its overloads). A type that is not a TImportable (an AnnotationType) gives no Import.
     */
    void importing(ImportDeclaration node, List<Type> importingTypes, SourceAnchors anchors) {
        Name named = TypeResolver.importedTypeName(node);
        IBinding binding = named.resolveBinding();
        if (binding instanceof ITypeBinding type && !(type.isRecovered() && ReferencedTypesVisitor.namesPackage(node))) {
            if (type.isRecovered()) {
                String name = named.getFullyQualifiedName();
                deferred.add(() -> imports(importingTypes, types.unresolvedType(name), node, anchors));
            } else if (TypeResolver.hasEntity(type)) {
                imports(importingTypes, types.entityOf(type), node, anchors);
            }
        } else {
            // a package (import p.*;): after all the declared packages exist, so that a declared one is not a stub
            String name = named.getFullyQualifiedName();
            deferred.add(() -> imports(importingTypes, model.stubPackageNamed(name), node, anchors));
        }
    }

    private void imports(List<Type> importingTypes, Object imported, ImportDeclaration node, SourceAnchors anchors) {
        if (imported instanceof TImportable importable) { // designed value: an AnnotationType is not importable
            for (Type importing : importingTypes) {
                Import association = new Import();
                association.setImportingEntity((TWithImports) importing);
                association.setImportedEntity(importable);
                anchor(association, () -> anchors.ofNode(node));
                model.repository().add(association);
            }
        }
    }

    /** The exception a {@code throws} clause declares. No location: the metamodel has no entity for the clause. */
    void declaredException(Method method, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> exception(entity, written, anchors, method::addDeclaredExceptions));
    }

    /** The exception a {@code catch} clause catches (each alternative of a multi-catch). */
    void caughtException(Method method, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> exception(entity, written, anchors, method::addCaughtExceptions));
    }

    /**
     * The exception a {@code throw} statement throws: the static type of the thrown expression ({@code throw e;}
     * throws the type of {@code e}). An unresolved type is an Exception stub. No exception when the expression has
     * no type (an undefined variable, a call that does not resolve).
     */
    void thrownException(Method method, Expression thrown, SourceAnchors anchors) {
        ITypeBinding binding = thrown.resolveTypeBinding();
        if (binding == null) { // designed value: the expression does not resolve, its type is unknown
            return;
        }
        if (binding.isRecovered()) {
            String name = TypeResolver.unresolvedOwner(thrown);
            types.unresolved(name, TypeResolver.UseKind.EXCEPTION);
            deferred.add(() -> exception(types.unresolvedType(name), thrown, anchors, method::addThrownExceptions));
        } else {
            target(binding, entity -> exception(entity, thrown, anchors, method::addThrownExceptions));
        }
    }

    /** The entity as a TThrowable; a type that is not throwable (invalid source) is reported and skipped. */
    private static void exception(Type entity, ASTNode node, SourceAnchors anchors, Consumer<TThrowable> action) {
        if (entity instanceof TThrowable throwable) {
            action.accept(throwable);
        } else {
            report(node, anchors, entity.getName() + " is not throwable: not an exception of the method");
        }
    }

    /** One line on stderr, like a JDT problem: invalid source is reported, the run goes on. */
    private static void report(ASTNode node, SourceAnchors anchors, String message) {
        int line = ((CompilationUnit) node.getRoot()).getLineNumber(node.getStartPosition());
        System.err.println(anchors.fileName() + ":" + line + ": " + message);
    }

    private void anchor(Inheritance inheritance, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        if (written != null) { // designed value: the implicit Inheritance has no anchor
            anchor(inheritance, () -> anchors.ofNode(written));
        }
    }

    /**
     * Runs the action on the entity of the type written, now, or after the creation of the stubs when the type is
     * unresolved; never when the type has no entity.
     */
    private void target(org.eclipse.jdt.core.dom.Type written, Consumer<Type> action) {
        ITypeBinding binding = written.resolveBinding();
        ITypeBinding element = binding == null || !binding.isArray() ? binding : binding.getElementType();
        // JDT gives no binding to a type written in a body it did not resolve, or the name of a parameterized type
        // that does not resolve: the type is named from the source, like an unresolved one (the visitor made its stub)
        if (element == null || TypeResolver.isUnresolved(element)) {
            String name = unresolvedName(written);
            if (name != null) { // designed value: a union or intersection type has no name
                CompilationUnit unit = (CompilationUnit) written.getRoot();
                deferred.add(() -> action.accept(types.bindinglessType(name, unit)));
            }
        } else {
            target(element, action);
        }
    }

    /**
     * A type variable is its TypeParameter; a recovered binding or a type of a record has no entity: no association.
     */
    private void target(ITypeBinding binding, Consumer<Type> action) {
        ITypeBinding element = binding.isArray() ? binding.getElementType() : binding;
        if (element.isTypeVariable()) {
            action.accept(typeParameter(element));
        } else if (TypeResolver.hasEntity(element)) {
            action.accept(types.entityOf(element));
        }
    }

    /** The TypeParameter of a type variable: its generic entity (declaring method or type) makes it. */
    private TypeParameter typeParameter(ITypeBinding variable) {
        if (variable.getDeclaringMethod() != null) {
            members.method(variable.getDeclaringMethod());
        } else {
            types.entityOf(variable.getDeclaringClass());
        }
        return types.typeParameterOf(variable);
    }

    /** The name {@link TypeResolver#unresolved} knows an unresolved written type by; null for a union or intersection. */
    private static String unresolvedName(org.eclipse.jdt.core.dom.Type written) {
        return switch (written) {
            case ParameterizedType parameterized -> unresolvedName(parameterized.getType());
            case ArrayType array -> unresolvedName(array.getElementType());
            case SimpleType simple -> simple.getName() instanceof SimpleName name
                    ? TypeResolver.writtenName(name)
                    : simple.getName().getFullyQualifiedName();
            case QualifiedType qualified -> TypeResolver.writtenName(qualified.getName());
            case NameQualifiedType qualified -> TypeResolver.writtenName(qualified.getName());
            default -> null; // union and intersection types: no name, no association
        };
    }
}
