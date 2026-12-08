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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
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
        ModelBuilder builder = new ModelBuilder(model);
        ASTParser parser = newParser();
        String[] encodings = new String[files.size()];
        java.util.Arrays.fill(encodings, StandardCharsets.UTF_8.name());
        parser.createASTs(files.toArray(String[]::new), encodings, new String[0], new FileASTRequestor() {
            @Override
            public void acceptAST(String sourceFilePath, CompilationUnit unit) {
                reportErrors(sourceFilePath, unit);
                builder.visit(unit);
            }
        }, null);
    }

    private ASTParser newParser() {
        Hashtable<String, String> compilerOptions = JavaCore.getOptions();
        JavaCore.setComplianceOptions(options.javaLevel(), compilerOptions);
        ASTParser parser = ASTParser.newParser(AST.getJLSLatest());
        parser.setKind(ASTParser.K_COMPILATION_UNIT);
        parser.setResolveBindings(true);
        parser.setCompilerOptions(compilerOptions);
        String[] sourceDirs = options.sourceDirs().stream().map(Path::toString).toArray(String[]::new);
        String[] encodings = new String[sourceDirs.length];
        java.util.Arrays.fill(encodings, StandardCharsets.UTF_8.name());
        parser.setEnvironment(options.classpath().toArray(String[]::new), sourceDirs, encodings, true);
        return parser;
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
