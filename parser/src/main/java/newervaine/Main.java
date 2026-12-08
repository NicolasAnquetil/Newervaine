package newervaine;

import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import newervaine.output.ModelWriter;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: command line entry point of the Java to FamixJava parser.
 * Collaborators: {@link SourceParser} fills a {@link FamixModel}; a {@link ModelWriter}
 * (chosen by --format) writes it to --output.
 * Main API: {@code main(String...)}; {@link #parseArguments(String[])} turns the command line into {@link Options}.
 * Command line: {@code --source <dir>} (repeatable), {@code --classpath <path>} (path-separated jars and
 * directories), {@code --java <level>} (default 21), {@code --format json|mse} (default json),
 * {@code --output <file>}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String... args) throws IOException {
        Options options = parseArguments(args);
        FamixModel model = new FamixModel();
        new SourceParser(options).parseInto(model);
        ModelWriter writer = ModelWriter.forFormat(options.format());
        try (OutputStream out = Files.newOutputStream(options.output())) {
            writer.write(model.repository(), out);
        }
    }

    static Options parseArguments(String[] args) {
        List<Path> sources = new ArrayList<>();
        List<String> classpath = new ArrayList<>();
        String level = Options.DEFAULT_JAVA_LEVEL;
        String format = Options.DEFAULT_FORMAT;
        Path output = null;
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
                default -> throw usage("unknown option " + option);
            }
        }
        if (sources.isEmpty()) {
            throw usage("at least one --source is required");
        }
        if (output == null) {
            throw usage("--output is required");
        }
        return new Options(sources, classpath, level, format, output);
    }

    private static IllegalArgumentException usage(String problem) {
        return new IllegalArgumentException(problem
                + "\nusage: --source <dir> [--source <dir>...] [--classpath <path>] [--java <level>]"
                + " [--format json|mse] --output <file>");
    }
}
