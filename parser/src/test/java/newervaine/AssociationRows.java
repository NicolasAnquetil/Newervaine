package newervaine;

import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.Access;
import org.moosetechnology.model.famix.famixjavaentities.EntityTyping;
import org.moosetechnology.model.famix.famixjavaentities.Implementation;
import org.moosetechnology.model.famix.famixjavaentities.Import;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Inheritance;
import org.moosetechnology.model.famix.famixjavaentities.Invocation;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.Reference;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixtraits.TSourceEntity;
import org.moosetechnology.model.famix.famixtraits.TThrowable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: test helper. Describes the associations of a model (Inheritance, Implementation, EntityTyping, Import,
 * Access, Invocation, Reference) and the exceptions of its methods as text rows, so tests compare them with the H, L,
 * E, G, X, I, R rows and the anchors of the worked examples.
 * Rows: {@code Inheritance Sub -> Super}, {@code Implementation Class -> Interface},
 * {@code EntityTyping <member key> -> Type} (member key as in {@link MemberRows#key}),
 * {@code Import Importing -> Imported} (a package as {@code Package:java.util}), and per method
 * {@code Method Type.signature declares|catches|throws Exception},
 * {@code Access <accessor> -> <variable key>} (then {@code write} for a write; the accessor as {@code Type.signature}),
 * {@code Invocation <sender> [receiver <variable key>|<Type>] <signature> -> <candidate key>} (the receiver only when
 * there is one; a receiver that is a type is {@code receiver Type System}), {@code Reference <referencer> -> Type}. An anchor row is the row, then
 * {@code file startPos-endPos encoding}; an association without anchor has no anchor row.
 * Collaborators: {@link MemberRows}.
 * Main API: {@link #rows(FamixModel)}, {@link #anchorRows(FamixModel)} (sorted lists, duplicates kept).
 */
final class AssociationRows {

    private AssociationRows() {
    }

    static List<String> rows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (Inheritance each : model.repository().all(Inheritance.class)) {
            rows.add(row(each));
        }
        for (Implementation each : model.repository().all(Implementation.class)) {
            rows.add(row(each));
        }
        for (EntityTyping each : model.repository().all(EntityTyping.class)) {
            rows.add(row(each));
        }
        for (Import each : model.repository().all(Import.class)) {
            rows.add(row(each));
        }
        for (Access each : model.repository().all(Access.class)) {
            rows.add(row(each));
        }
        for (Invocation each : model.repository().all(Invocation.class)) {
            rows.add(row(each));
        }
        for (Reference each : model.repository().all(Reference.class)) {
            rows.add(row(each));
        }
        rows.addAll(exceptionRows(model));
        Collections.sort(rows);
        return rows;
    }

    static List<String> anchorRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        List<TSourceEntity> associations = new ArrayList<>();
        associations.addAll(model.repository().all(Inheritance.class));
        associations.addAll(model.repository().all(Implementation.class));
        associations.addAll(model.repository().all(EntityTyping.class));
        associations.addAll(model.repository().all(Import.class));
        associations.addAll(model.repository().all(Access.class));
        associations.addAll(model.repository().all(Invocation.class));
        associations.addAll(model.repository().all(Reference.class));
        for (TSourceEntity each : associations) {
            if (each.getSourceAnchor() != null) {
                IndexedFileAnchor anchor = (IndexedFileAnchor) each.getSourceAnchor();
                rows.add(row(each) + " " + anchor.getFileName() + " " + anchor.getStartPos() + "-"
                        + anchor.getEndPos() + " " + anchor.getEncoding());
            }
        }
        Collections.sort(rows);
        return rows;
    }

    private static String row(TSourceEntity association) {
        return switch (association) {
            case Inheritance i -> "Inheritance " + name(i.getSubclass()) + " -> " + name(i.getSuperclass());
            case Implementation i -> "Implementation " + name(i.getImplementingClass()) + " -> " + name(i.getMyInterface());
            case EntityTyping t -> "EntityTyping " + MemberRows.key((NamedEntity) t.getTypedEntity()) + " -> "
                    + name(t.getDeclaredType());
            case Import i -> "Import " + name(i.getImportingEntity()) + " -> " + name(i.getImportedEntity());
            case Access a -> "Access " + methodKey((Method) a.getAccessor()) + " -> "
                    + MemberRows.key((NamedEntity) single(a.getCandidates())) + (Boolean.TRUE.equals(a.getIsWrite()) ? " write" : "");
            case Invocation i -> "Invocation " + methodKey((Method) i.getSender())
                    + (i.getReceiver() == null ? "" : " receiver " + receiver(i.getReceiver())) + " " + i.getSignature()
                    + " -> " + MemberRows.key((NamedEntity) single(i.getCandidates()));
            case Reference r -> "Reference " + methodKey((Method) r.getReferencer()) + " -> " + name(r.getReferredEntity());
            default -> throw new IllegalArgumentException(association.toString());
        };
    }

    private static String receiver(Object receiver) {
        return receiver instanceof Type type ? type.getName() : MemberRows.key((NamedEntity) receiver);
    }

    /** The one candidate: exactly one (G22), a different count fails. */
    private static Object single(java.util.Collection<?> candidates) {
        if (candidates.size() != 1) {
            throw new IllegalStateException("not one candidate: " + candidates);
        }
        return candidates.iterator().next();
    }

    private static String methodKey(Method method) {
        return ((Type) method.getParentType()).getName() + "." + method.getSignature();
    }

    private static String name(Object entity) {
        if (entity instanceof Package p) {
            return "Package:" + TypeRows.qualifiedName(p);
        }
        return ((NamedEntity) entity).getName();
    }

    private static List<String> exceptionRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (Method method : model.repository().all(Method.class)) {
            String key = "Method " + ((Type) method.getParentType()).getName() + "." + method.getSignature();
            for (TThrowable each : method.getDeclaredExceptions()) {
                rows.add(key + " declares " + name(each));
            }
            for (TThrowable each : method.getCaughtExceptions()) {
                rows.add(key + " catches " + name(each));
            }
            for (TThrowable each : method.getThrownExceptions()) {
                rows.add(key + " throws " + name(each));
            }
        }
        return rows;
    }
}
