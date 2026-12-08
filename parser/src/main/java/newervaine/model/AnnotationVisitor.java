package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.Annotation;
import org.eclipse.jdt.core.dom.ArrayInitializer;
import org.eclipse.jdt.core.dom.ChildListPropertyDescriptor;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.IMemberValuePairBinding;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.MarkerAnnotation;
import org.eclipse.jdt.core.dom.MemberValuePair;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.NormalAnnotation;
import org.eclipse.jdt.core.dom.PackageDeclaration;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SingleMemberAnnotation;
import org.eclipse.jdt.core.dom.StructuralPropertyDescriptor;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstance;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstanceAttribute;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixtraits.TWithAnnotationInstances;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Purpose: gives the annotations of a compilation unit their {@link AnnotationInstance}s and
 * {@link AnnotationInstanceAttribute}s (docs/entities/AnnotationInstance.md, AnnotationInstanceAttribute.md).
 * Collaborators: {@link DeclaredEntities} (the annotated entity), {@link TypeResolver} (the annotation type, declared
 * or stub), {@link MemberResolver} (the element, declared or stub), {@link SourceAnchors}; {@link ModelBuilder} runs
 * it after the visitors that create the entities.
 * Invariants: an annotation in the modifiers of a declaration (type, method, field, enum constant, annotation type
 * element, parameter, local variable, catch / lambda parameter) or of a package declaration ({@code package-info.java})
 * is an AnnotationInstance of its annotation type; one per variable of a declaration with several declarators
 * ({@code @A int a, b;}). A type use ({@code List<@A String>}), a type parameter, a module, a record and an annotation
 * inside an annotation or a default value give nothing. An annotation whose type does not resolve gets a stub
 * AnnotationType (a use as annotation makes the stub an AnnotationType) and a stub element per name written
 * ({@code value} for {@code @A(5)}).
 * Anchor of the instance: the whole annotation; of an attribute: the element-value pair, the value alone for the single
 * element form {@code @A(5)} (element {@code value}). {@code value} is the source text of the value, quotes kept; an
 * enum constant, a class literal or an array is text too, with no Access or Reference (moosetechnology/Famix#1163).
 * An attribute whose value is a nested annotation, or an array holding one, is not made (not represented).
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class AnnotationVisitor extends ASTVisitor {

    private static final String VALUE = "value";

    private final TypeResolver types;
    private final MemberResolver members;
    private final SourceAnchors anchors;
    private final DeclaredEntities entities;
    private final FamixModel model;
    /** Runs an action once the stubs of the unresolved types exist. */
    private final Consumer<Runnable> later;

    AnnotationVisitor(FamixModel model, TypeResolver types, MemberResolver members, SourceAnchors anchors,
            DeclaredEntities entities, Consumer<Runnable> later) {
        this.later = later;
        this.model = model;
        this.types = types;
        this.members = members;
        this.anchors = anchors;
        this.entities = entities;
    }

    @Override
    public boolean visit(RecordDeclaration node) {
        return false;
    }

    /** Invalid source: a method JDT gives no binding is skipped with its body (see {@link MemberDeclarationVisitor}). */
    @Override
    public boolean visit(org.eclipse.jdt.core.dom.MethodDeclaration node) {
        return node.resolveBinding() != null;
    }

    @Override
    public boolean visit(MarkerAnnotation node) {
        instances(node, List.of());
        return false;
    }

    @Override
    public boolean visit(SingleMemberAnnotation node) {
        // the element `value`: JDT's binding of the pair. Invalid source only (the run goes on after source errors):
        // no annotation binding, or an annotation type without an element `value`
        IMemberValuePairBinding[] pairs = node.resolveAnnotationBinding() == null
                ? new IMemberValuePairBinding[0]
                : node.resolveAnnotationBinding().getDeclaredMemberValuePairs();
        instances(node, List.of(new Pair(VALUE, pairs.length > 0 ? pairs[0].getMethodBinding() : null,
                node.getValue(), node.getValue())));
        return false;
    }

    @Override
    public boolean visit(NormalAnnotation node) {
        List<Pair> pairs = new ArrayList<>();
        for (Object each : node.values()) {
            MemberValuePair pair = (MemberValuePair) each;
            IMemberValuePairBinding binding = pair.resolveMemberValuePairBinding();
            pairs.add(new Pair(pair.getName().getIdentifier(), binding == null ? null : binding.getMethodBinding(),
                    pair, pair.getValue()));
        }
        instances(node, pairs);
        return false;
    }

    /** An element-value pair: the element name, its binding (null for invalid source: no such element), the node to anchor, the value. */
    private record Pair(String name, IMethodBinding element, ASTNode anchored, Expression value) { }

    /**
     * One instance per annotated entity. An annotation type that does not resolve (absent from the classpath) is a stub
     * AnnotationType, with a stub element per name written: made once the stubs of the unresolved types exist.
     */
    private void instances(Annotation node, List<Pair> pairs) {
        if (!declares(node)) {
            return;
        }
        List<NamedEntity> annotated = entities.annotatedBy(node.getParent());
        ITypeBinding binding = node.resolveTypeBinding();
        if (binding != null && TypeResolver.hasEntity(binding)) {
            for (NamedEntity each : annotated) {
                AnnotationInstance instance = instance(each, (AnnotationType) types.entityOf(binding), node);
                for (Pair pair : pairs) {
                    if (pair.element() != null) { // null for invalid source only: the element does not exist in the annotation type
                        attribute(instance, members.annotationTypeAttribute(pair.element()), pair);
                    }
                }
            }
        } else if (!annotated.isEmpty()) {
            Name name = node.getTypeName();
            String written = name instanceof SimpleName simple ? TypeResolver.writtenName(simple) : name.getFullyQualifiedName();
            types.unresolved(written, TypeResolver.UseKind.ANNOTATION);
            pairs.stream().filter(pair -> !containsAnnotation(pair.value()))
                    .forEach(pair -> members.unresolvedElement(written, pair.name()));
            later.accept(() -> {
                for (NamedEntity each : annotated) {
                    AnnotationInstance instance = instance(each, (AnnotationType) types.unresolvedType(written), node);
                    for (Pair pair : pairs) {
                        attribute(instance, members.unresolvedElementStub(written, pair.name()), pair);
                    }
                }
            });
        }
    }

    private AnnotationInstance instance(NamedEntity annotated, AnnotationType type, Annotation node) {
        AnnotationInstance instance = new AnnotationInstance();
        instance.setAnnotatedEntity((TWithAnnotationInstances) annotated);
        instance.setAnnotationType(type);
        instance.setSourceAnchor(anchors.ofNode(node));
        model.repository().add(instance);
        return instance;
    }

    private void attribute(AnnotationInstance instance, AnnotationTypeAttribute element, Pair pair) {
        if (containsAnnotation(pair.value())) {
            return; // a nested annotation is not represented
        }
        AnnotationInstanceAttribute attribute = new AnnotationInstanceAttribute();
        attribute.setParentAnnotationInstance(instance);
        attribute.setAnnotationTypeAttribute(element);
        attribute.setValue(anchors.textOf(pair.value()));
        attribute.setSourceAnchor(anchors.ofNode(pair.anchored()));
        model.repository().add(attribute);
    }

    private static boolean containsAnnotation(Expression value) {
        if (value instanceof ArrayInitializer array) {
            return array.expressions().stream().anyMatch(each -> containsAnnotation((Expression) each));
        }
        return value instanceof Annotation;
    }

    /** True for an annotation among the modifiers of a declaration or of a package (not a type use, a default value, a value). */
    private static boolean declares(Annotation node) {
        StructuralPropertyDescriptor location = node.getLocationInParent();
        return location == PackageDeclaration.ANNOTATIONS_PROPERTY
                || location instanceof ChildListPropertyDescriptor list && list.getId().startsWith("modifiers");
    }
}
