package newervaine;

import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import newervaine.output.ModelWriter;
import org.eclipse.jdt.core.JavaCore;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


/**
 * Purpose: command line entry point of the Java to FamixJava parser.
 * Collaborators: {@link SourceParser} fills a {@link FamixModel}; a {@link ModelWriter}
 * (chosen by --format) writes it to --output.
 * Usage errors (bad option, missing or unknown value, missing source directory) print the message on stderr
 * and exit with status 2.
 * Main API: {@code main(String...)}; {@link #run}; {@link #parseArguments(String[])} turns the command line into {@link Options}.
 * Command line: {@code --source <dir>} (repeatable), {@code --classpath <path>} (path-separated jars and
 * directories), {@code --java <level>} (default 21), {@code --format json|mse} (default json),
 * {@code --output <file>}, {@code --root <dir>} (project root, default the current directory; the file names
 * of source anchors are relative to it; every source directory must be under it), {@code --anchor assoc|entity}
 * (default assoc: the associations are anchored as well as the named entities; entity: the named entities only).
 */
public final class Main {

    private Main() {
    }

    public static void main(String... args) throws IOException {
        int status = run(args, System.err);
        if (status != 0) {
            System.exit(status);
        }
    }

    /** Runs the parser; returns the exit status: 0, or 2 after a usage error (message on {@code err}). */
    static int run(String[] args, PrintStream err) throws IOException {
        Options options;
        ModelWriter writer;
        try {
            options = parseArguments(args);
            writer = ModelWriter.forFormat(options.format());
        } catch (IllegalArgumentException e) {
            err.println(e.getMessage());
            return 2;
        }
        FamixModel model = new FamixModel();
        new SourceParser(options).parseInto(model);
        try (OutputStream out = Files.newOutputStream(options.output())) {
            writer.write(model.repository(), out);
        }
        return 0;
    }

    static Options parseArguments(String[] args) {
        List<Path> sources = new ArrayList<>();
        List<String> classpath = new ArrayList<>();
        String level = Options.DEFAULT_JAVA_LEVEL;
        String format = Options.DEFAULT_FORMAT;
        Path output = null;
        Path root = Path.of("").toAbsolutePath();
        boolean anchorsAssociations = true;
        for (int i = 0; i < args.length; i++) {
            String option = args[i];
            if (i + 1 >= args.length) {
                throw usage("missing value for " + option);
            }
            String value = args[++i];
            switch (option) {
                case "--source" -> sources.add(Path.of(value));
                case "--classpath" -> {
                    for (String entry : value.split(File.pathSeparator)) {
                        if (!entry.isEmpty()) {
                            classpath.add(entry);
                        }
                    }
                }
                case "--java" -> level = value;
                case "--format" -> format = value;
                case "--output" -> output = Path.of(value);
                case "--root" -> root = Path.of(value).toAbsolutePath().normalize();
                case "--anchor" -> anchorsAssociations = switch (value) {
                    case "assoc" -> true;
                    case "entity" -> false;
                    default -> throw usage("unknown anchor setting " + value + " (assoc or entity)");
                };
                default -> throw usage("unknown option " + option);
            }
        }
        for (Path source : sources) {
            if (!Files.isDirectory(source)) {
                throw usage("source directory not found: " + source);
            }
            if (!source.toAbsolutePath().normalize().startsWith(root)) {
                throw usage("source directory " + source + " is not under the root " + root);
            }
        }
        if (!JavaCore.getAllVersions().contains(level)) {
            throw usage("unknown Java level " + level + " (one of " + JavaCore.getAllVersions() + ")");
        }
        if (sources.isEmpty()) {
            throw usage("at least one --source is required");
        }
        if (output == null) {
            throw usage("--output is required");
        }
        return new Options(sources, classpath, level, format, output, root, anchorsAssociations);
    }

    private static IllegalArgumentException usage(String problem) {
        return new IllegalArgumentException(problem
                + "\nusage: --source <dir> [--source <dir>...] [--classpath <path>] [--java <level>]"
                + " [--format json|mse] [--root <dir>] [--anchor assoc|entity] --output <file>");
    }
}
