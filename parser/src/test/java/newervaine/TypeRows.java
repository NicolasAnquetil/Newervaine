package newervaine;

import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.AnnotationType;
import org.moosetechnology.model.famix.famixjavaentities.Enum;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Interface;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixtraits.TPackage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Purpose: test helper. Runs the parser and describes the Types and the anchors of the model as text rows,
 * so tests compare them with the Type rows and the anchor (S) rows of the worked examples.
 * Row of a type: {@code Kind name [flags] | containers}; flags in this order: {@code stub}, the visibility,
 * {@code abstract}, {@code final}, {@code static} (only those that hold); containers: {@code parentPackage=a.b},
 * {@code typeContainer=Kind:name}, {@code annotationTypesContainer=Kind:name} (only those set).
 * Row of an anchor: {@code name file startPos-endPos encoding}.
 * Collaborators: {@link SourceParser}, {@link FamixModel}.
 * Main API: {@link #parse(Path...)}, {@link #typeRows(FamixModel)} (sorted lists, duplicates kept), {@link #anchorRows(FamixModel)}.
 */
final class TypeRows {

    private TypeRows() {
    }

    /** Parses the source directories; the project root is the first one. */
    static FamixModel parse(Path... sourceDirs) throws IOException {
        return parseWithRoot(sourceDirs[0], sourceDirs);
    }

    static FamixModel parseWithRoot(Path root, Path... sourceDirs) throws IOException {
        FamixModel model = new FamixModel();
        Options options = new Options(List.of(sourceDirs), List.of(), Options.DEFAULT_JAVA_LEVEL,
                Options.DEFAULT_FORMAT, Path.of("unused"), root);
        new SourceParser(options).parseInto(model);
        return model;
    }

    /** One row per Type entity, sorted; two entities with the same row give two equal rows (nothing is hidden). */
    static List<String> typeRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (Type type : model.repository().all(Type.class)) {
            rows.add(row(type));
        }
        Collections.sort(rows);
        return rows;
    }

    /** One row per anchored entity: its name, then the anchor. Fails if an anchor is not on a Type. */
    static List<String> anchorRows(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (Type type : model.repository().all(Type.class)) {
            if (type.getSourceAnchor() != null) {
                IndexedFileAnchor anchor = (IndexedFileAnchor) type.getSourceAnchor();
                rows.add(type.getName() + " " + anchor.getFileName() + " " + anchor.getStartPos() + "-"
                        + anchor.getEndPos() + " " + anchor.getEncoding());
            }
        }
        Collections.sort(rows);
        return rows;
    }

    static String row(Type type) {
        List<String> flags = new ArrayList<>();
        List<String> containers = new ArrayList<>();
        if (Boolean.TRUE.equals(type.getIsStub())) {
            flags.add("stub");
        }
        switch (type) {
            case org.moosetechnology.model.famix.famixjavaentities.Class c -> {
                add(flags, c.getVisibility());
                addIf(flags, c.getIsAbstract(), "abstract");
                addIf(flags, c.getIsFinal(), "final");
                addIf(flags, c.getIsClassSide(), "static");
                parentPackage(containers, c.getParentPackage());
            }
            case Interface i -> {
                add(flags, i.getVisibility());
                addIf(flags, i.getIsFinal(), "final");
                addIf(flags, i.getIsClassSide(), "static");
                parentPackage(containers, i.getParentPackage());
            }
            case Enum e -> add(flags, e.getVisibility());
            case AnnotationType a -> {
                add(flags, a.getVisibility());
                parentPackage(containers, a.getParentPackage());
                if (a.getAnnotationTypesContainer() != null) {
                    containers.add("annotationTypesContainer=" + describe(a.getAnnotationTypesContainer()));
                }
            }
            default -> { }
        }
        if (type.getTypeContainer() != null) {
            containers.add("typeContainer=" + describe(type.getTypeContainer()));
        }
        return type.getClass().getSimpleName() + " " + type.getName()
                + (flags.isEmpty() ? "" : " " + String.join(" ", flags)) + " |"
                + (containers.isEmpty() ? "" : " " + String.join(" ", containers));
    }

    /** {@code Package:java.lang}, {@code Class:Outer} or {@code Method:run()} (the container of a local class). */
    static String describe(Object container) {
        if (container instanceof Package p) {
            return "Package:" + qualifiedName(p);
        }
        if (container instanceof Method m) {
            return "Method:" + m.getSignature();
        }
        return container.getClass().getSimpleName() + ":" + ((Type) container).getName();
    }

    static String qualifiedName(Package p) {
        return p.getParentPackage() == null
                ? p.getName()
                : qualifiedName((Package) p.getParentPackage()) + "." + p.getName();
    }

    private static void parentPackage(List<String> containers, TPackage parent) {
        if (parent != null) {
            containers.add("parentPackage=" + qualifiedName((Package) parent));
        }
    }

    private static void add(List<String> flags, String visibility) {
        if (visibility != null) {
            flags.add(visibility);
        }
    }

    private static void addIf(List<String> flags, Boolean value, String flag) {
        if (Boolean.TRUE.equals(value)) {
            flags.add(flag);
        }
    }
}
