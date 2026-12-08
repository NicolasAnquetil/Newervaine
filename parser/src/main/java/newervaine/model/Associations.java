package newervaine.model;

import org.eclipse.jdt.core.dom.ArrayType;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.ImportDeclaration;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.NameQualifiedType;
import org.eclipse.jdt.core.dom.ParameterizedType;
import org.eclipse.jdt.core.dom.QualifiedName;
import org.eclipse.jdt.core.dom.QualifiedType;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.SimpleType;
import org.moosetechnology.model.famix.famixjavaentities.EntityTyping;
import org.moosetechnology.model.famix.famixjavaentities.Implementation;
import org.moosetechnology.model.famix.famixjavaentities.Import;
import org.moosetechnology.model.famix.famixjavaentities.Inheritance;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixtraits.TCanImplement;
import org.moosetechnology.model.famix.famixtraits.TImplementable;
import org.moosetechnology.model.famix.famixtraits.TImportable;
import org.moosetechnology.model.famix.famixtraits.TWithImports;
import org.moosetechnology.model.famix.famixtraits.TThrowable;
import org.moosetechnology.model.famix.famixtraits.TType;
import org.moosetechnology.model.famix.famixtraits.TTypedEntity;
import org.moosetechnology.model.famix.famixtraits.TWithInheritances;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Purpose: creates the structural associations of the model (Inheritance, Implementation, EntityTyping, Import)
 * and the exception relations of the methods, from the types as written in the source.
 * Collaborators: {@link AssociationVisitor} calls it for each construct; {@link TypeResolver} gives the entity of a
 * type; {@link SourceAnchors} the anchor (the type as written); {@link ModelBuilder} owns the one instance and calls
 * {@link #createDeferred()} from {@code finish()}.
 * Invariants: an association whose target is an unresolved type (absent from the classpath) cannot be created before
 * {@link TypeResolver#createUnresolvedTypes()}, which needs all the uses: it is kept and created by
 * {@link #createDeferred()}. A parameterized use ({@code Box<Integer>}) gives the plain association to the generic
 * type (Parametric* associations and Concretizations come with the generics slice). An array type is typed by its
 * element type (the metamodel has no array entity). A type with no entity (type variable, type of a record) gives no
 * association (TypeParameters come with the generics slice). No {@code previous} / {@code next}.
 * Main API: {@link #inheritance}, {@link #implementation}, {@link #typing}, {@link #importing}, {@link #declaredException}, {@link #caughtException},
 * {@link #thrownException}, {@link #createDeferred()}.
 */
final class Associations {

    private final FamixModel model;
    private final TypeResolver types;
    private final List<Runnable> deferred = new ArrayList<>();

    Associations(FamixModel model, TypeResolver types) {
        this.model = model;
        this.types = types;
    }

    /** Creates what waited for the stubs of the unresolved types; to call after {@link TypeResolver#createUnresolvedTypes()}. */
    void createDeferred() {
        deferred.forEach(Runnable::run);
        deferred.clear();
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
        Inheritance inheritance = new Inheritance();
        inheritance.setSubclass((TWithInheritances) subclass);
        inheritance.setSuperclass((TWithInheritances) superclass);
        anchor(inheritance, written, anchors);
        model.repository().add(inheritance);
    }

    /** The Implementation of an interface by a class, anchored on the interface as written. */
    void implementation(Type implementingClass, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> {
            // invalid source, where an unresolved name is used as an interface and as an exception, can have
            // another kind of stub: no Implementation then (JDT errors do not stop the run)
            if (entity instanceof TImplementable implemented) {
                Implementation implementation = new Implementation();
                implementation.setImplementingClass((TCanImplement) implementingClass);
                implementation.setMyInterface(implemented);
                implementation.setSourceAnchor(anchors.ofNode(written));
                model.repository().add(implementation);
            }
        });
    }

    /** The EntityTyping of a variable or of a method (its return type) to the type as written, which anchors it. */
    void typing(TTypedEntity typedEntity, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        target(written, entity -> {
            EntityTyping typing = new EntityTyping();
            typing.setTypedEntity(typedEntity);
            typing.setDeclaredType((TType) entity);
            typing.setSourceAnchor(anchors.ofNode(written));
            model.repository().add(typing);
        });
    }

    /**
     * One Import per top-level type of the file for this import declaration, anchored on the whole declaration. The
     * imported entity is the type the declaration names: the imported type; for {@code import p.*;} the Package
     * {@code p}; for a static import ({@code import static X.m;}, {@code import static X.*;}) the type {@code X}
     * (the metamodel cannot point to the members: an Attribute is not importable, and a method name stands for all
     * its overloads). A type that is not a TImportable (an AnnotationType) gives no Import.
     */
    void importing(ImportDeclaration node, List<Type> importingTypes, SourceAnchors anchors) {
        Name named = node.isStatic() && !node.isOnDemand() ? ((QualifiedName) node.getName()).getQualifier() : node.getName();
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
                association.setSourceAnchor(anchors.ofNode(node));
                model.repository().add(association);
            }
        }
    }

    /** The exception a {@code throws} clause declares. No location: the metamodel has no entity for the clause. */
    void declaredException(Method method, org.eclipse.jdt.core.dom.Type written) {
        target(written, entity -> exception(entity, method::addDeclaredExceptions));
    }

    /** The exception a {@code catch} clause catches (each alternative of a multi-catch). */
    void caughtException(Method method, org.eclipse.jdt.core.dom.Type written) {
        target(written, entity -> exception(entity, method::addCaughtExceptions));
    }

    /**
     * The exception a {@code throw} statement throws: the static type of the thrown expression ({@code throw e;}
     * throws the type of {@code e}). An unresolved type is an Exception stub.
     */
    void thrownException(Method method, Expression thrown) {
        ITypeBinding binding = thrown.resolveTypeBinding();
        if (binding.isRecovered()) {
            String name = ReferencedTypesVisitor.unresolvedOwner(thrown);
            types.unresolved(name, TypeResolver.UseKind.EXCEPTION);
            deferred.add(() -> exception(types.unresolvedType(name), method::addThrownExceptions));
        } else {
            target(binding, entity -> exception(entity, method::addThrownExceptions));
        }
    }

    /** The entity as a TThrowable; a type that is not throwable (invalid source) is not an exception of the method. */
    private static void exception(Type entity, Consumer<TThrowable> action) {
        if (entity instanceof TThrowable throwable) {
            action.accept(throwable);
        }
    }

    private static void anchor(Inheritance inheritance, org.eclipse.jdt.core.dom.Type written, SourceAnchors anchors) {
        if (written != null) { // designed value: the implicit Inheritance has no anchor
            inheritance.setSourceAnchor(anchors.ofNode(written));
        }
    }

    /**
     * Runs the action on the entity of the type written, now, or after the creation of the stubs when the type is
     * unresolved; never when the type has no entity.
     */
    private void target(org.eclipse.jdt.core.dom.Type written, Consumer<Type> action) {
        ITypeBinding binding = written.resolveBinding();
        ITypeBinding element = binding.isArray() ? binding.getElementType() : binding;
        if (element.isRecovered()) {
            String name = unresolvedName(written);
            deferred.add(() -> action.accept(types.unresolvedType(name)));
        } else {
            target(element, action);
        }
    }

    private void target(ITypeBinding binding, Consumer<Type> action) {
        if (TypeResolver.hasEntity(binding)) {
            action.accept(types.entityOf(binding));
        }
    }

    /** The name {@link TypeResolver#unresolved} knows an unresolved written type by. */
    private static String unresolvedName(org.eclipse.jdt.core.dom.Type written) {
        return switch (written) {
            case ParameterizedType parameterized -> unresolvedName(parameterized.getType());
            case ArrayType array -> unresolvedName(array.getElementType());
            case SimpleType simple -> simple.getName() instanceof SimpleName name
                    ? ReferencedTypesVisitor.writtenName(name)
                    : simple.getName().getFullyQualifiedName();
            case QualifiedType qualified -> ReferencedTypesVisitor.writtenName(qualified.getName());
            case NameQualifiedType qualified -> ReferencedTypesVisitor.writtenName(qualified.getName());
            default -> throw new IllegalArgumentException(written.toString());
        };
    }
}
