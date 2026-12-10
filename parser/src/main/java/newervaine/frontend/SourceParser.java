package newervaine.frontend;

import newervaine.Options;
import newervaine.model.ModelBuilder;
import newervaine.model.FamixModel;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.compiler.IProblem;
import org.eclipse.jdt.core.dom.AST;
import org.eclipse.jdt.core.dom.ASTParser;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.FileASTRequestor;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Purpose: the JDT front end. Parses every {@code .java} file under the source directories in one batch,
 * with bindings resolved, and hands each CompilationUnit to the {@link ModelBuilder}.
 * Collaborators: {@link Options} (source directories, classpath, Java level), {@link ModelBuilder},
 * {@link FamixModel}. JDT errors are reported on stderr; they do not stop the parsing.
 * Main API: {@link #parseInto(FamixModel)}.
 */
public final class SourceParser {

    private final Options options;

    public SourceParser(Options options) {
        this.options = options;
    }

    public void parseInto(FamixModel model) throws IOException {
        List<String> files = javaFiles();
        ModelBuilder builder = new ModelBuilder(model, this::findTypes, options.anchorsAssociations());
        ASTParser parser = newParser();
        parser.createASTs(files.toArray(String[]::new), utf8(files.size()), new String[0], new FileASTRequestor() {
            @Override
            public void acceptAST(String sourceFilePath, CompilationUnit unit) {
                if (Path.of(sourceFilePath).getFileName().toString().equals("module-info.java")) {
                    return; // a module declaration is not in any package
                }
                reportErrors(sourceFilePath, unit);
                Path file = Path.of(sourceFilePath);
                try {
                    builder.visit(unit, file, fileNameRelativeToRoot(file));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }, null);
        builder.finish();
    }

    /** The bindings of the types of these qualified names that exist (sources, classpath, JDK), by name. */
    private Map<String, ITypeBinding> findTypes(Collection<String> qualifiedNames) {
        Map<String, String> names = new HashMap<>();
        for (String name : qualifiedNames) {
            names.put("L" + name.replace('.', '/') + ";", name);
        }
        Map<String, ITypeBinding> found = new HashMap<>();
        newParser().createASTs(new String[0], new String[0], names.keySet().toArray(String[]::new), new FileASTRequestor() {
            @Override
            public void acceptBinding(String key, IBinding binding) {
                if (binding instanceof ITypeBinding type && !type.isRecovered()) {
                    found.put(names.get(key), type);
                }
            }
        }, null);
        return found;
    }

    /** Path of a file relative to the project root, with {@code /} separators. */
    private String fileNameRelativeToRoot(Path file) {
        return options.root().toAbsolutePath().normalize().relativize(file.normalize()).toString().replace('\\', '/');
    }

    private ASTParser newParser() {
        ASTParser parser = ASTParser.newParser(AST.getJLSLatest());
        parser.setKind(ASTParser.K_COMPILATION_UNIT);
        parser.setResolveBindings(true);
        parser.setBindingsRecovery(true);
        parser.setCompilerOptions(compilerOptions(options.javaLevel()));
        String[] sourceDirs = options.sourceDirs().stream().map(Path::toString).toArray(String[]::new);
        parser.setEnvironment(options.classpath().toArray(String[]::new), sourceDirs, utf8(sourceDirs.length), true);
        return parser;
    }

    /** JDT compiler options for a Java level ("21"): source, target and compliance are set to it. */
    static Map<String, String> compilerOptions(String javaLevel) {
        Hashtable<String, String> compilerOptions = JavaCore.getOptions();
        JavaCore.setComplianceOptions(javaLevel, compilerOptions);
        return compilerOptions;
    }

    private static String[] utf8(int count) {
        String[] encodings = new String[count];
        Arrays.fill(encodings, StandardCharsets.UTF_8.name());
        return encodings;
    }

    private List<String> javaFiles() throws IOException {
        List<String> files = new ArrayList<>();
        for (Path dir : options.sourceDirs()) {
            try (Stream<Path> walk = Files.walk(dir)) {
                walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p))
                        .map(p -> p.toAbsolutePath().toString())
                        .sorted()
                        .forEach(files::add);
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        }
        return files;
    }

    private static void reportErrors(String path, CompilationUnit unit) {
        for (IProblem problem : unit.getProblems()) {
            if (problem.isError()) {
                System.err.println(path + ":" + problem.getSourceLineNumber() + ": " + problem.getMessage());
            }
        }
    }
}
