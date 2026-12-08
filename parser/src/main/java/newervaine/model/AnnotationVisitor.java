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
import org.eclipse.jdt.core.dom.NormalAnnotation;
import org.eclipse.jdt.core.dom.PackageDeclaration;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SingleMemberAnnotation;
import org.eclipse.jdt.core.dom.StructuralPropertyDescriptor;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstance;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationInstanceAttribute;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;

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
 * inside an annotation or a default value give nothing; neither does an annotation whose type does not resolve.
 * Anchor of the instance: the whole annotation; of an attribute: the element-value pair, the value alone for the single
 * element form {@code @A(5)} (element {@code value}). {@code value} is the source text of the value, quotes kept; an
 * enum constant, a class literal or an array is text too, with no Access or Reference (moosetechnology/Famix#1163).
 * An attribute whose value is a nested annotation, or an array holding one, is not made (not represented).
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class AnnotationVisitor extends ASTVisitor {

    private final TypeResolver types;
    private final MemberResolver members;
    private final SourceAnchors anchors;
    private final DeclaredEntities entities;
    private final FamixModel model;

    AnnotationVisitor(FamixModel model, TypeResolver types, MemberResolver members, SourceAnchors anchors,
            DeclaredEntities entities) {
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

    @Override
    public boolean visit(MarkerAnnotation node) {
        instances(node, instance -> { });
        return false;
    }

    @Override
    public boolean visit(SingleMemberAnnotation node) {
        instances(node, instance -> {
            // the element `value`: JDT's binding of the pair, absent when the annotation type has no such element
            IMemberValuePairBinding[] pairs = node.resolveAnnotationBinding().getDeclaredMemberValuePairs();
            if (pairs.length > 0) {
                attribute(instance, pairs[0].getMethodBinding(), node.getValue(), node.getValue());
            }
        });
        return false;
    }

    @Override
    public boolean visit(NormalAnnotation node) {
        instances(node, instance -> {
            for (Object each : node.values()) {
                MemberValuePair pair = (MemberValuePair) each;
                IMemberValuePairBinding binding = pair.resolveMemberValuePairBinding();
                if (binding != null) { // designed: the element does not exist in the annotation type
                    attribute(instance, binding.getMethodBinding(), pair, pair.getValue());
                }
            }
        });
        return false;
    }

    /** One instance per annotated entity; {@code fill} adds its attributes. */
    private void instances(Annotation node, java.util.function.Consumer<AnnotationInstance> fill) {
        if (!declares(node)) {
            return;
        }
        ITypeBinding binding = node.resolveTypeBinding();
        if (binding == null || !TypeResolver.hasEntity(binding)) { // designed: an annotation type absent from the classpath
            return;
        }
        for (NamedEntity annotated : entities.annotatedBy(node.getParent())) {
            AnnotationInstance instance = new AnnotationInstance();
            instance.setAnnotatedEntity((org.moosetechnology.model.famix.famixtraits.TWithAnnotationInstances) annotated);
            instance.setAnnotationType((AnnotationType) types.entityOf(binding));
            instance.setSourceAnchor(anchors.ofNode(node));
            model.repository().add(instance);
            fill.accept(instance);
        }
    }

    private void attribute(AnnotationInstance instance, IMethodBinding element, ASTNode anchored, Expression value) {
        if (containsAnnotation(value)) {
            return; // a nested annotation is not represented
        }
        AnnotationInstanceAttribute attribute = new AnnotationInstanceAttribute();
        attribute.setParentAnnotationInstance(instance);
        attribute.setAnnotationTypeAttribute(members.annotationTypeAttribute(element));
        attribute.setValue(anchors.textOf(value));
        attribute.setSourceAnchor(anchors.ofNode(anchored));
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
