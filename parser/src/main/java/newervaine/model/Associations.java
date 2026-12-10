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

import newervaine.model.SourceAnchors.Position;
import newervaine.model.TypeResolver.Scope;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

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
 * {@link TypeResolver#createUnresolvedTypes(TypeLookup)}, which needs all the uses: it is kept, as a value
 * ({@link Deferred}: entities, names, {@link SourceAnchors.Position}s, never the AST or the source of its file), and
 * created by {@link #createDeferred()}; its class may depend on the target (Parametric* or not, Inheritance or none). A raw use ({@code List}), the implicit superclass ({@code Enum<E>}: nothing is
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
 * {@link #thrownException}, {@link #createDeferred()}, {@link #defer(Deferred)}.
 */
final class Associations {

    private final FamixModel model;
    private final TypeResolver types;
    private final MemberResolver members;
    private final List<Deferred> deferred = new ArrayList<>();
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
     * What waits for the stubs of the unresolved types (see {@link #createDeferred()}). Values only (entities, names,
     * {@link Position}s, {@link Argument}s): never an AST node, a unit, a {@link SourceAnchors} or a visitor, so that
     * the source of a file is not kept after it is visited.
     */
    sealed interface Deferred permits DeferredAccess, DeferredInvocation, DeferredReference, DeferredInheritance,
            DeferredImplementation, DeferredTyping, DeferredTypeImport, DeferredPackageImport, DeferredException,
            DeferredBound, DeferredConcretization, AnnotationVisitor.DeferredInstances { }

    private record DeferredAccess(Method accessor, String owner, String field, Position at, boolean isWrite)
            implements Deferred { }

    /** {@code classSide}: the receiver is the stub of {@code owner} ({@code Bar.m()}), else {@code receiver}, or none. */
    private record DeferredInvocation(Method sender, TInvocationsReceiver receiver, boolean classSide, String owner,
            String signature, Position at) implements Deferred { }

    private record DeferredReference(Method referencer, Unresolved target, Position at, List<Argument> arguments)
            implements Deferred { }

    private record DeferredInheritance(Type subclass, Unresolved target, Position at, List<Argument> arguments)
            implements Deferred { }

    private record DeferredImplementation(Type implementingClass, Unresolved target, Position at,
            List<Argument> arguments) implements Deferred { }

    private record DeferredTyping(TTypedEntity typedEntity, Unresolved target, Position at, List<Argument> arguments)
            implements Deferred { }

    private record DeferredTypeImport(List<Type> importingTypes, String name, Position at) implements Deferred { }

    private record DeferredPackageImport(List<Type> importingTypes, String name, Position at) implements Deferred { }

    private record DeferredException(Method method, ExceptionKind kind, Unresolved target, Position at)
            implements Deferred { }

    private record DeferredBound(TypeParameter parameter, String name) implements Deferred { }

    /** The Concretization of a type argument that is an unresolved type (and its nested typing). */
    private record DeferredConcretization(TParametricAssociation association, TypeParameter parameter,
            Argument argument) implements Deferred { }

    /**
     * The type an association waits for: the stub of {@code name} (no scope), or what a name written with no binding
     * stands for in its {@link Scope}, a type that exists or a stub.
     */
    private record Unresolved(String name, Scope scope) {

        Type entity(TypeResolver types) {
            return scope == null ? types.unresolvedType(name) : types.bindinglessType(name, scope);
        }
    }

    /** The three exception relations of a method. */
    private enum ExceptionKind {
        DECLARED, CAUGHT, THROWN;

        void add(Method method, TThrowable exception) {
            switch (this) {
                case DECLARED -> method.addDeclaredExceptions(exception);
                case CAUGHT -> method.addCaughtExceptions(exception);
                case THROWN -> method.addThrownExceptions(exception);
            }
        }
    }

    /**
     * Gives the association its anchor when the associations are anchored. The anchor is added to the repository
     * when made, so it is made only when it is used.
     * @param at null when nothing is written (an implicit superclass, an inferred type argument, an EnumValue)
     */
    private void anchor(TAssociation association, Position at) {
        if (anchored && at != null) {
            association.setSourceAnchor(at.anchor(model));
        }
    }

    /**
     * The Access of a behaviour to a variable, anchored on the name of the variable at its use. A read has
     * {@code isWrite} false (an unset one would mean unknown, docs/entities/Access.md); a compound assignment or an
     * increment is one write Access (the metamodel cannot mark both).
     */
    void access(Method accessor, TAccessible variable, Position at, boolean isWrite) {
        Access access = new Access();
        access.setAccessor(accessor);
        access.addCandidates(variable);
        access.setIsWrite(isWrite);
        anchor(access, at);
        model.repository().add(access);
    }

    /** The Access to the stub of a field of an unresolved type ({@code x.field}, {@code Bar.CONST}), made at the end of the run. */
    void unresolvedAccess(Method accessor, String owner, String field, Position at, boolean isWrite) {
        deferred.add(new DeferredAccess(accessor, owner, field, at, isWrite));
    }

    /**
     * The Invocation of a method (or constructor), the one candidate. The receiver is the one written; none for a
     * call without receiver ({@code m()}) and for a constructor call.
     * @param receiver the variable or type the message is sent to, null when none is written
     */
    void invocation(Method sender, TInvocationsReceiver receiver, Method candidate, Position at) {
        invocation(sender, receiver, candidate, at, List.of());
    }

    /**
     * The Invocation of a generic method, with the type arguments written or inferred
     * ({@link #methodArguments}): a ParametricInvocation with one Concretization per type parameter of the method;
     * a plain Invocation when there is none.
     */
    void invocation(Method sender, TInvocationsReceiver receiver, Method candidate, Position at,
            List<Argument> arguments) {
        boolean parametric = isParametric(candidate, arguments);
        Invocation invocation = parametric ? new ParametricInvocation() : new Invocation();
        invocation.setSender(sender);
        if (receiver != null) { // designed value: no receiver for m() and new X()
            invocation.setReceiver(receiver);
        }
        invocation.setSignature(candidate.getSignature());
        invocation.addCandidates(candidate);
        anchor(invocation, at);
        model.repository().add(invocation);
        if (parametric) {
            concretizations((ParametricInvocation) invocation, candidate, arguments);
        }
    }

    /**
     * The type arguments of a call of a generic method: the ones written ({@code Util.<String>m()}), else the ones the
     * compiler inferred, one per type parameter of the method. Empty (so a plain Invocation) when the method is not
     * generic, or when an inferred argument cannot be resolved (a capture, an intersection, an unresolved type).
     */
    List<Argument> methodArguments(IMethodBinding method, List<?> written, SourceAnchors anchors) {
        if (!MemberResolver.declarationOf(method).isGenericMethod()) {
            return List.of();
        }
        List<Argument> arguments = new ArrayList<>();
        if (!written.isEmpty()) {
            for (Object each : written) {
                org.eclipse.jdt.core.dom.Type node = (org.eclipse.jdt.core.dom.Type) each;
                arguments.add(argument(node.resolveBinding(), node, anchors));
            }
        } else if (method.isParameterizedMethod()) {
            for (ITypeBinding each : method.getTypeArguments()) {
                if (each.isCapture() || each.isWildcardType() || each.isIntersectionType() || each.isRecovered()) {
                    return List.of();
                }
                arguments.add(argument(each, null, null));
            }
        }
        return arguments;
    }

    /**
     * The Invocation of a method of an unresolved type, made at the end of the run: the candidate is the stub the
     * use made ({@link MemberResolver#unresolvedMethod}), the signature its own (name and argument types at the call
     * site).
     * @param receiver the variable the message is sent to; null when none is written, or when {@code classSide}
     * @param classSide true when the receiver is the unresolved type itself ({@code Bar.m()}): its stub, made at the end
     */
    void unresolvedInvocation(Method sender, TInvocationsReceiver receiver, boolean classSide, String owner,
            String signature, Position at) {
        deferred.add(new DeferredInvocation(sender, receiver, classSide, owner, signature, at));
    }

    /** The Reference of a behaviour to the type written (as a creation or a class literal), anchored on it. */
    void reference(Method referencer, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        Position at = anchors.positionOf(written);
        List<Argument> arguments = argumentsOf(written, anchors);
        target(written, entity -> reference(referencer, entity, at, arguments),
                unresolved -> new DeferredReference(referencer, unresolved, at, arguments));
    }

    /**
     * The Reference of a behaviour to the type a name stands for, used as an expression ({@code Foo.m()},
     * {@code Foo.CONST}), anchored on the name as written. A name JDT could not resolve is the stub of the
     * unresolved type, found at the end of the run.
     */
    void reference(Method referencer, Name named, SourceAnchors anchors) {
        Position at = anchors.positionOf(named);
        if (named.resolveBinding() instanceof ITypeBinding type && !type.isRecovered()) {
            target(type, entity -> reference(referencer, entity, at, List.of()));
        } else {
            String owner = TypeResolver.unresolvedOwner(named);
            types.unresolved(owner, TypeResolver.UseKind.CLASS);
            deferred.add(new DeferredReference(referencer, new Unresolved(owner, null), at, List.of()));
        }
    }

    private void reference(Method referencer, Type referred, Position at, List<Argument> arguments) {
        boolean parametric = isParametric(referred, arguments);
        Reference reference = parametric ? new ParametricReference() : new Reference();
        reference.setReferencer(referencer);
        reference.setReferredEntity(referred);
        anchor(reference, at);
        model.repository().add(reference);
        if (parametric) {
            concretizations((ParametricReference) reference, referred, arguments);
        }
    }

    /** Creates what waited for the stubs of the unresolved types; to call after {@link TypeResolver#createUnresolvedTypes(TypeLookup)}. */
    void createDeferred() {
        stubsExist = true;
        for (int i = 0; i < deferred.size(); i++) { // what runs may add more (an argument of a deferred association)
            create(deferred.get(i));
        }
        deferred.clear();
    }

    /** Creates this after the stubs of the unresolved types exist: at once if they already do. */
    void defer(Deferred waiting) {
        if (stubsExist) {
            create(waiting);
        } else {
            deferred.add(waiting);
        }
    }

    private void create(Deferred waiting) {
        switch (waiting) {
            case DeferredAccess access -> access(access.accessor(),
                    members.unresolvedAttributeStub(access.owner(), access.field()), access.at(), access.isWrite());
            case DeferredInvocation call -> invocation(call.sender(),
                    call.classSide() ? (TInvocationsReceiver) types.unresolvedType(call.owner()) : call.receiver(),
                    members.unresolvedMethodStub(call.owner(), call.signature()), call.at());
            case DeferredReference reference -> reference(reference.referencer(), reference.target().entity(types),
                    reference.at(), reference.arguments());
            case DeferredInheritance inheritance -> inheritance(inheritance.subclass(),
                    inheritance.target().entity(types), inheritance.at(), inheritance.arguments());
            case DeferredImplementation implementation -> implementation(implementation.implementingClass(),
                    implementation.target().entity(types), implementation.at(), implementation.arguments());
            case DeferredTyping typing -> typing(typing.typedEntity(), typing.target().entity(types), typing.at(),
                    typing.arguments());
            case DeferredTypeImport imported -> imports(imported.importingTypes(), types.unresolvedType(imported.name()),
                    imported.at());
            case DeferredPackageImport imported -> imports(imported.importingTypes(),
                    model.stubPackageNamed(imported.name()), imported.at());
            case DeferredException exception -> exception(exception.method(), exception.kind(),
                    exception.target().entity(types), exception.at());
            case DeferredBound bound -> bound.parameter().setUpperBound((TBound) types.unresolvedType(bound.name()));
            case DeferredConcretization concretization -> nested(concretization.association(),
                    concretization.parameter(), concretization.argument(),
                    types.unresolvedType(concretization.argument().unresolvedName()));
            case AnnotationVisitor.DeferredInstances instances -> instances.create(model, types, members);
        }
    }

    /**
     * The upper bound of a type parameter whose first bound does not resolve ({@code T extends Missing}): the stub of
     * the unresolved type, named from the source. A resolved bound is set when the TypeParameter is made.
     */
    void unresolvedBound(TypeParameter parameter, org.eclipse.jdt.core.dom.Type bound) {
        ITypeBinding binding = bound.resolveBinding();
        if (binding != null && TypeResolver.isUnresolved(binding)) { // designed value: null when JDT could not resolve it at all
            defer(new DeferredBound(parameter, unresolvedName(bound)));
        }
    }

    /**
     * A type argument of a parameterized use, taken from the source while its unit is visited, reduced to what has an
     * entity of its own (see {@link #argument}).
     * @param binding the reduced binding; null when the argument reduces to nothing (no binding)
     * @param hasEntity whether it stands for a type: a type variable, {@code Object} for {@code ?}, a type with an
     *     entity, an unresolved type written in the source
     * @param written the position of the argument as written, null when nothing is written (a diamond, an inferred
     *     method type argument): it anchors the Concretization
     * @param reduced the position of the reduced argument as written ({@code Foo} in {@code ? extends Foo}), null when
     *     not written: it anchors the nested ParametricEntityTyping
     * @param unresolvedName the name of the stub, for an unresolved type written in the source; else null
     * @param inner the type arguments of the reduced argument as written ({@code Map<String, List<Integer>>}); empty
     *     when not written
     * The binding is kept, not resolved to an entity at once: the entity is made only if the association is parametric.
     * JDT keeps it alive until the end of the batch anyway.
     */
    record Argument(ITypeBinding binding, boolean hasEntity, Position written, Position reduced, String unresolvedName,
            List<Argument> inner) { }

    /**
     * The argument of this binding, written by {@code node} (null when nothing is written, then {@code anchors} too),
     * stripped of what has no entity of its own: a capture is its wildcard, a wildcard its bound, an array its element
     * type (as typings do). A bare wildcard stays (it stands for {@code Object}).
     */
    private static Argument argument(ITypeBinding binding, org.eclipse.jdt.core.dom.Type node, SourceAnchors anchors) {
        Position written = node == null ? null : anchors.positionOf(node);
        ITypeBinding reduced = binding;
        org.eclipse.jdt.core.dom.Type reducedNode = node;
        while (reduced != null && !isReduced(reduced)) {
            if (reduced.isCapture()) {
                reduced = reduced.getWildcard();
            } else if (reduced.isWildcardType()) {
                reducedNode = reducedNode instanceof WildcardType wildcard ? wildcard.getBound() : null;
                reduced = reduced.getBound();
            } else {
                reducedNode = reducedNode instanceof ArrayType array ? array.getElementType() : null;
                reduced = reduced.getElementType();
            }
        }
        if (reduced == null) {
            return new Argument(null, false, written, null, null, List.of());
        }
        boolean unresolved = TypeResolver.isUnresolved(reduced);
        boolean hasEntity = reduced.isWildcardType() || reduced.isTypeVariable()
                // an unresolved type is named from the source, so only when written
                || (unresolved ? reducedNode != null : TypeResolver.hasEntity(reduced));
        if (reducedNode == null) {
            return new Argument(reduced, hasEntity, written, null, null, List.of());
        }
        return new Argument(reduced, hasEntity, written, anchors.positionOf(reducedNode),
                unresolved ? unresolvedName(reducedNode) : null, argumentsOf(reducedNode, anchors));
    }

    /** True if the binding has nothing to strip: not a capture, a bounded wildcard or an array. */
    private static boolean isReduced(ITypeBinding binding) {
        return !binding.isCapture() && !(binding.isWildcardType() && binding.getBound() != null) && !binding.isArray();
    }

    /**
     * The type arguments of a use of a parameterized type: the ones written, else (diamond, {@code var}) the ones of its
     * binding; none for a raw or a plain type. An array is its element type.
     */
    private static List<Argument> argumentsOf(org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        org.eclipse.jdt.core.dom.Type element = written instanceof ArrayType array ? array.getElementType() : written;
        if (element instanceof ParameterizedType parameterized && !parameterized.typeArguments().isEmpty()) {
            List<Argument> arguments = new ArrayList<>();
            for (Object each : parameterized.typeArguments()) {
                org.eclipse.jdt.core.dom.Type node = (org.eclipse.jdt.core.dom.Type) each;
                arguments.add(argument(node.resolveBinding(), node, anchors));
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
                arguments.add(argument(each, null, null));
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
    private void concretizations(TParametricAssociation association, Object generic, List<Argument> arguments) {
        List<TypeParameter> parameters = types.typeParametersOf((TParametricEntity) generic);
        for (int i = 0; i < parameters.size(); i++) { // isParametric made sure: one argument per type parameter
            concretization(association, parameters.get(i), arguments.get(i));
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
                && arguments.stream().allMatch(Argument::hasEntity);
    }

    /**
     * The Concretization of a type parameter by an argument that {@link Argument#hasEntity()}: a type variable is its
     * TypeParameter, a wildcard its bound ({@code Object} for {@code ?}), the others their entity; an unresolved type
     * once its stub exists. A nested parameterized argument also gets its ParametricEntityTyping (see
     * {@link #concretizations}).
     */
    private void concretization(TParametricAssociation association, TypeParameter parameter, Argument argument) {
        ITypeBinding binding = argument.binding();
        if (binding.isWildcardType()) {
            concretization(association, parameter, argument, types.objectEntity());
        } else if (binding.isTypeVariable()) {
            concretization(association, parameter, argument, typeParameter(binding));
        } else if (TypeResolver.isUnresolved(binding)) {
            defer(new DeferredConcretization(association, parameter, argument));
        } else {
            nested(association, parameter, argument, types.entityOf(binding));
        }
    }

    private void concretization(TParametricAssociation association, TypeParameter parameter, Argument argument,
            Type entity) {
        Concretization concretization = new Concretization();
        concretization.setTriggeringAssociation(association);
        concretization.setTypeParameter(parameter);
        concretization.setTypeArgument((TTypeArgument) entity);
        anchor(concretization, argument.written());
        model.repository().add(concretization);
    }

    /**
     * The Concretization to the entity of a type argument; when the argument is itself a parameterized type written in
     * the source, also its ParametricEntityTyping. An inferred argument (diamond, {@code var}, inferred method argument)
     * has none: nothing is written to anchor it.
     */
    private void nested(TParametricAssociation association, TypeParameter parameter, Argument argument, Type entity) {
        concretization(association, parameter, argument, entity);
        if (argument.reduced() != null && isParametric(entity, argument.inner())) {
            ParametricEntityTyping typing = new ParametricEntityTyping();
            typing.setDeclaredType((TType) entity);
            anchor(typing, argument.reduced());
            model.repository().add(typing);
            concretizations(typing, entity, argument.inner());
        }
    }

    /** The Inheritance of a type to its (implicit) superclass: nothing in the source is its text, no anchor. */
    void inheritance(Type subclass, ITypeBinding superclass) {
        target(superclass, entity -> inheritance(subclass, entity, null, List.of()));
    }

    /** The Inheritance of a type to the type written after {@code extends} (or {@code new}). */
    void inheritance(Type subclass, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        Position at = anchors.positionOf(written);
        List<Argument> arguments = argumentsOf(written, anchors);
        target(written, entity -> inheritance(subclass, entity, at, arguments),
                unresolved -> new DeferredInheritance(subclass, unresolved, at, arguments));
    }

    /** @param at null for the implicit superclass: nothing is written */
    private void inheritance(Type subclass, Type superclass, Position at, List<Argument> arguments) {
        if (!(superclass instanceof TWithInheritances inherited)) {
            // only invalid source: an unresolved name used as an exception and as a superclass has an Exception stub
            // (a Class), which is fine; anything else here is a kind that cannot be extended
            report(at, "cannot extend " + superclass.getName() + ": no Inheritance");
            return;
        }
        boolean parametric = isParametric(superclass, arguments);
        Inheritance inheritance = parametric ? new ParametricInheritance() : new Inheritance();
        inheritance.setSubclass((TWithInheritances) subclass);
        inheritance.setSuperclass(inherited);
        anchor(inheritance, at);
        model.repository().add(inheritance);
        if (parametric) {
            concretizations((ParametricInheritance) inheritance, superclass, arguments);
        }
    }

    /** The Implementation of an interface by a class, anchored on the interface as written. */
    void implementation(Type implementingClass, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        Position at = anchors.positionOf(written);
        List<Argument> arguments = argumentsOf(written, anchors);
        target(written, entity -> implementation(implementingClass, entity, at, arguments),
                unresolved -> new DeferredImplementation(implementingClass, unresolved, at, arguments));
    }

    private void implementation(Type implementingClass, Type implemented, Position at, List<Argument> arguments) {
        if (!(implemented instanceof TImplementable implementable)) {
            report(at, "cannot implement " + implemented.getName() + ": not an interface, no Implementation");
            return;
        }
        boolean parametric = isParametric(implemented, arguments);
        Implementation implementation = parametric ? new ParametricImplementation() : new Implementation();
        implementation.setImplementingClass((TCanImplement) implementingClass);
        implementation.setMyInterface(implementable);
        anchor(implementation, at);
        model.repository().add(implementation);
        if (parametric) {
            concretizations((ParametricImplementation) implementation, implemented, arguments);
        }
    }

    /** The EntityTyping of a variable or of a method (its return type) to the type as written, which anchors it. */
    void typing(TTypedEntity typedEntity, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        typing(typedEntity, written, written, anchors);
    }

    /** As {@link #typing(TTypedEntity, org.eclipse.jdt.core.dom.Type, SourceAnchors)}, anchored on another node ({@code var}). */
    void typing(TTypedEntity typedEntity, org.eclipse.jdt.core.dom.Type target, ASTNode anchored,
            SourceAnchors anchors) {
        Position at = anchors.positionOf(anchored);
        List<Argument> arguments = argumentsOf(target, anchors);
        target(target, entity -> typing(typedEntity, entity, at, arguments),
                unresolved -> new DeferredTyping(typedEntity, unresolved, at, arguments));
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
        Position at = anchors.positionOf(anchored);
        target(inferred, entity -> typing(typedEntity, entity, at, argumentsOf(inferred)));
    }

    /** The EntityTyping of an EnumValue to its enum: nothing is written, no anchor. */
    void typing(TTypedEntity typedEntity, Type declaredType) {
        typing(typedEntity, declaredType, null, List.of());
    }

    private void typing(TTypedEntity typedEntity, Type declaredType, Position at, List<Argument> arguments) {
        boolean parametric = isParametric(declaredType, arguments);
        EntityTyping typing = parametric ? new ParametricEntityTyping() : new EntityTyping();
        typing.setTypedEntity(typedEntity);
        typing.setDeclaredType((TType) declaredType);
        anchor(typing, at);
        model.repository().add(typing);
        if (parametric) {
            concretizations((ParametricEntityTyping) typing, declaredType, arguments);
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
        Position at = anchors.positionOf(node);
        if (binding instanceof ITypeBinding type && !(type.isRecovered() && ReferencedTypesVisitor.namesPackage(node))) {
            if (type.isRecovered()) {
                deferred.add(new DeferredTypeImport(importingTypes, named.getFullyQualifiedName(), at));
            } else if (TypeResolver.hasEntity(type)) {
                imports(importingTypes, types.entityOf(type), at);
            }
        } else {
            // a package (import p.*;): after all the declared packages exist, so that a declared one is not a stub
            deferred.add(new DeferredPackageImport(importingTypes, named.getFullyQualifiedName(), at));
        }
    }

    private void imports(List<Type> importingTypes, Object imported, Position at) {
        if (imported instanceof TImportable importable) { // designed value: an AnnotationType is not importable
            for (Type importing : importingTypes) {
                Import association = new Import();
                association.setImportingEntity((TWithImports) importing);
                association.setImportedEntity(importable);
                anchor(association, at);
                model.repository().add(association);
            }
        }
    }

    /** The exception a {@code throws} clause declares. No location: the metamodel has no entity for the clause. */
    void declaredException(Method method, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        exception(method, ExceptionKind.DECLARED, written, anchors);
    }

    /** The exception a {@code catch} clause catches (each alternative of a multi-catch). */
    void caughtException(Method method, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        exception(method, ExceptionKind.CAUGHT, written, anchors);
    }

    private void exception(Method method, ExceptionKind kind, org.eclipse.jdt.core.dom.Type written,
            SourceAnchors anchors) {
        Position at = anchors.positionOf(written);
        target(written, entity -> exception(method, kind, entity, at),
                unresolved -> new DeferredException(method, kind, unresolved, at));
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
        Position at = anchors.positionOf(thrown);
        if (binding.isRecovered()) {
            String name = TypeResolver.unresolvedOwner(thrown);
            types.unresolved(name, TypeResolver.UseKind.EXCEPTION);
            deferred.add(new DeferredException(method, ExceptionKind.THROWN, new Unresolved(name, null), at));
        } else {
            target(binding, entity -> exception(method, ExceptionKind.THROWN, entity, at));
        }
    }

    /** The entity as an exception of the method; a type that is not throwable (invalid source) is reported and skipped. */
    private static void exception(Method method, ExceptionKind kind, Type entity, Position at) {
        if (entity instanceof TThrowable throwable) {
            kind.add(method, throwable);
        } else {
            report(at, entity.getName() + " is not throwable: not an exception of the method");
        }
    }

    /** One line on stderr, like a JDT problem: invalid source is reported, the run goes on. */
    private static void report(Position at, String message) {
        System.err.println(at.fileName() + ":" + at.line() + ": " + message);
    }

    /**
     * Runs {@code now} on the entity of the type written; when the type is unresolved, defers what {@code later} makes
     * of its name, until the stubs exist. Nothing when the type has no entity.
     */
    private void target(org.eclipse.jdt.core.dom.Type written, Consumer<Type> now,
            Function<Unresolved, Deferred> later) {
        ITypeBinding binding = written.resolveBinding();
        ITypeBinding element = binding == null || !binding.isArray() ? binding : binding.getElementType();
        // JDT gives no binding to a type written in a body it did not resolve, or the name of a parameterized type
        // that does not resolve: the type is named from the source, like an unresolved one (the visitor made its stub)
        if (element == null || TypeResolver.isUnresolved(element)) {
            String name = unresolvedName(written);
            if (name != null) { // designed value: a union or intersection type has no name
                deferred.add(later.apply(new Unresolved(name, Scope.of((CompilationUnit) written.getRoot()))));
            }
        } else {
            target(element, now);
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
