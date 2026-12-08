package newervaine.verveinej;

import newervaine.Options;
import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixtraits.TNamedEntity;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Purpose: test harness of the tests ported from VerveineJ (#64). Runs the parser on a resource project of
 * {@code src/test/resources/verveinej} into an in-memory model, and finds entities in it by kind and name,
 * like the helpers of VerveineJ's test base class (written here, equivalent in meaning).
 * Collaborators: {@link SourceParser}, {@link FamixModel}; the {@code VerveineJ*Test} classes.
 * Invariants: the project root is {@link #RESOURCES}, so the file names of anchors are relative to it.
 * Main API: {@link #parse(String, String...)}, {@link #all}, {@link #named}, {@link #first}, {@link #detect}.
 */
final class VerveineJModel {

    /** Where the resource projects are (the tests run in the directory of the parser). */
    static final Path RESOURCES = Path.of("src/test/resources/verveinej");

    private VerveineJModel() {
    }

    /**
     * Parses the resource directories (or files) with the given classpath entries (relative to the resources).
     * An entry of {@code projects} is a path under {@link #RESOURCES}.
     */
    static FamixModel parse(String project, String... classpath) {
        return parse(List.of(project), classpath);
    }

    static FamixModel parse(List<String> projects, String... classpath) {
        return parseAtJavaLevel(Options.DEFAULT_JAVA_LEVEL, projects, classpath);
    }

    /** As {@link #parse(List, String...)}, at a Java level ({@code 1.7}: a source tree may then define java.lang). */
    static FamixModel parseAtJavaLevel(String level, List<String> projects, String... classpath) {
        if (projects.stream().anyMatch(project -> project.endsWith(".java"))) {
            return parseFiles(level, projects, classpath);
        }
        return parse(level, projects.stream().map(RESOURCES::resolve).toList(), RESOURCES, classpath);
    }

    /**
     * Parses single files: JDT takes directories as source path, so the files are copied, at the same path
     * relative to the resources, to a temporary project (its root), the way VerveineJ is given files.
     */
    private static FamixModel parseFiles(String level, List<String> files, String... classpath) {
        Path project = null;
        try {
            project = Files.createTempDirectory("verveinej-port");
            for (String file : files) {
                Path copy = project.resolve(file);
                Files.createDirectories(copy.getParent());
                Files.copy(RESOURCES.resolve(file), copy);
            }
            return parse(level, List.of(project), project, classpath);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            delete(project);
        }
    }

    /** Deletes a temporary project; the model is complete once parsed, nothing reads the files later. */
    private static void delete(Path project) {
        if (project == null) {
            return; // designed value: the directory could not be created
        }
        try (Stream<Path> walk = Files.walk(project)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static FamixModel parse(String level, List<Path> sources, Path root, String... classpath) {
        FamixModel model = new FamixModel();
        List<String> libs = new ArrayList<>();
        for (String entry : classpath) {
            libs.add(RESOURCES.resolve(entry).toString());
        }
        Options options = new Options(sources, libs, level, Options.DEFAULT_FORMAT,
                Path.of("unused"), root);
        try {
            new SourceParser(options).parseInto(model);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return model;
    }

    /** Fame leaves a boolean that was never set null, and the exporters drop a false one: null is false. */
    static boolean isTrue(Boolean flag) {
        return flag != null && flag;
    }

    /**
     * True for a constructor: `isConstructor` is derived and the model jar does not compute it; the criterion is the name
     * of the class (the parent type), as in Method.md. The typing is not looked at, so a test can assert it is absent.
     */
    static boolean isConstructor(Method method) {
        return method.getName().equals(((TNamedEntity) method.getParentType()).getName());
    }

    /** All the entities of a kind (including its subclasses), in creation order. */
    static <T> List<T> all(FamixModel model, Class<T> kind) {
        Collection<T> found = model.repository().all(kind);
        return new ArrayList<>(found);
    }

    /** The entities of a kind with a name. */
    static <T extends TNamedEntity> List<T> named(FamixModel model, Class<T> kind, String name) {
        return all(model, kind).stream().filter(e -> name.equals(e.getName())).toList();
    }

    /** The first entity of a kind with a name, null if there is none (the question of the tests that look for one). */
    static <T extends TNamedEntity> T detect(FamixModel model, Class<T> kind, String name) {
        return named(model, kind, name).stream().findFirst().orElse(null);
    }

    /** The first entity of a kind with a name; fails if there is none. */
    static <T extends TNamedEntity> T first(FamixModel model, Class<T> kind, String name) {
        return named(model, kind, name).getFirst();
    }
}
