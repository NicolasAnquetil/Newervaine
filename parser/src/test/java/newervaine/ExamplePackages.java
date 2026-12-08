package newervaine;

import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.Package;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Purpose: test helper. Runs the parser on a source directory and describes the Packages of the model
 * as {@code qualifiedName -> "isStub"} so tests compare them with the package rows of an example.
 * Collaborators: {@link SourceParser}, {@link FamixModel}.
 * Main API: {@link #parse(Path)}, {@link #packagesOf(FamixModel)}, {@link #example(String)}.
 */
final class ExamplePackages {

    private ExamplePackages() {
    }

    static Path example(String name) {
        return Path.of("src/test/resources/examples", name);
    }

    static FamixModel parse(Path sourceDir) throws IOException {
        FamixModel model = new FamixModel();
        Options options = new Options(List.of(sourceDir), List.of(), Options.DEFAULT_JAVA_LEVEL,
                Options.DEFAULT_FORMAT, Path.of("unused"));
        new SourceParser(options).parseInto(model);
        return model;
    }

    /** Qualified name (built from parentPackage) to the stub flag, sorted by name. */
    static Map<String, Boolean> packagesOf(FamixModel model) {
        Map<String, Boolean> result = new TreeMap<>();
        for (Package p : model.repository().all(Package.class)) {
            result.put(qualifiedName(p), Boolean.TRUE.equals(p.getIsStub()));
        }
        return result;
    }

    static String qualifiedName(Package p) {
        return p.getParentPackage() == null
                ? p.getName()
                : qualifiedName((Package) p.getParentPackage()) + "." + p.getName();
    }
}
