package newervaine;

import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.Attribute;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Initializer;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixjavaentities.Parameter;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.LocalVariable;
import org.moosetechnology.model.famix.famixjavaentities.ImplicitVariable;
import org.moosetechnology.model.famix.famixjavaentities.EnumValue;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: test helper. Describes the members and the variables of a model (Methods, Initializers, Attributes,
 * EnumValues, AnnotationTypeAttributes, Parameters, LocalVariables, ImplicitVariables) as text rows, so tests
 * compare them with the rows and the anchors (S rows) of the worked examples.
 * Key of an entity: {@code Kind Owner.name}; a method is {@code Kind Type.signature}; a variable of a method is
 * {@code Kind Type.signature.name}. Row: {@code key | flags}, flags in this order: {@code name=...} (methods),
 * {@code stub}, the visibility, {@code abstract}, {@code final}, {@code static}, {@code synchronized},
 * {@code kind=default}, {@code block} (an initialization block), {@code transient}, {@code volatile} (only those
 * that hold). Row of an anchor: {@code key file startPos-endPos encoding}.
 * Collaborators: {@link TypeRows}.
 * Main API: {@link #rows(FamixModel)}, {@link #anchorRows(FamixModel)} (sorted lists, duplicates kept).
 */
final class MemberRows {

    private MemberRows() {
    }

    static List<String> rows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (NamedEntity entity : members(model)) {
            rows.add(key(entity) + " |" + flags(entity));
        }
        Collections.sort(rows);
        return rows;
    }

    static List<String> anchorRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (NamedEntity entity : members(model)) {
            if (entity.getSourceAnchor() != null) {
                IndexedFileAnchor anchor = (IndexedFileAnchor) entity.getSourceAnchor();
                rows.add(key(entity) + " " + anchor.getFileName() + " " + anchor.getStartPos() + "-"
                        + anchor.getEndPos() + " " + anchor.getEncoding());
            }
        }
        Collections.sort(rows);
        return rows;
    }

    private static List<NamedEntity> members(FamixModel model) {
        List<NamedEntity> all = new ArrayList<>();
        all.addAll(model.repository().all(Method.class));
        all.addAll(model.repository().all(Attribute.class));
        all.addAll(model.repository().all(EnumValue.class));
        all.addAll(model.repository().all(AnnotationTypeAttribute.class));
        all.addAll(model.repository().all(Parameter.class));
        all.addAll(model.repository().all(LocalVariable.class));
        all.addAll(model.repository().all(ImplicitVariable.class));
        return all;
    }

    static String key(NamedEntity entity) {
        String kind = entity.getClass().getSimpleName();
        return switch (entity) {
            case Method m -> kind + " " + ((Type) m.getParentType()).getName() + "." + m.getSignature();
            case Attribute a -> kind + " " + ((Type) a.getParentType()).getName() + "." + a.getName();
            case AnnotationTypeAttribute a -> kind + " " + ((Type) a.getParentType()).getName() + "." + a.getName();
            case EnumValue e -> kind + " " + ((Type) e.getParentEnum()).getName() + "." + e.getName();
            case Parameter p -> kind + " " + methodKey((Method) p.getParentBehaviouralEntity()) + "." + p.getName();
            case LocalVariable l -> kind + " " + methodKey((Method) l.getParentBehaviouralEntity()) + "." + l.getName();
            case ImplicitVariable i -> kind + " " + methodKey((Method) i.getParentBehaviouralEntity()) + "." + i.getName();
            default -> throw new IllegalArgumentException(kind);
        };
    }

    private static String methodKey(Method method) {
        return ((Type) method.getParentType()).getName() + "." + method.getSignature();
    }

    private static String flags(NamedEntity entity) {
        List<String> flags = new ArrayList<>();
        switch (entity) {
            case Method m -> {
                flags.add("name=" + m.getName());
                addIf(flags, m.getIsStub(), "stub");
                if (m.getVisibility() != null) {
                    flags.add(m.getVisibility());
                }
                addIf(flags, m.getIsAbstract(), "abstract");
                addIf(flags, m.getIsFinal(), "final");
                addIf(flags, m.getIsClassSide(), "static");
                addIf(flags, m.getIsSynchronized(), "synchronized");
                if (m.getKind() != null) {
                    flags.add("kind=" + m.getKind());
                }
                if (m instanceof Initializer i) {
                    addIf(flags, i.getIsInitializationBlock(), "block");
                }
            }
            case Attribute a -> {
                addIf(flags, a.getIsStub(), "stub");
                if (a.getVisibility() != null) {
                    flags.add(a.getVisibility());
                }
                addIf(flags, a.getIsFinal(), "final");
                addIf(flags, a.getIsClassSide(), "static");
                addIf(flags, a.getIsTransient(), "transient");
                addIf(flags, a.getIsVolatile(), "volatile");
            }
            case EnumValue e -> addIf(flags, e.getIsStub(), "stub");
            case Parameter p -> addIf(flags, p.getIsFinal(), "final");
            case LocalVariable l -> addIf(flags, l.getIsFinal(), "final");
            default -> { }
        }
        return flags.isEmpty() ? "" : " " + String.join(" ", flags);
    }

    private static void addIf(List<String> flags, Boolean value, String flag) {
        if (Boolean.TRUE.equals(value)) {
            flags.add(flag);
        }
    }
}
