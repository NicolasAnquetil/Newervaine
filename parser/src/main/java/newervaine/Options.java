package newervaine;

import java.nio.file.Path;
import java.util.List;

/**
 * Purpose: the parsed command line of the parser.
 * Collaborators: built by {@link Main}; read by {@link newervaine.frontend.SourceParser}
 * (source directories, classpath, Java level) and by {@link newervaine.output.ModelWriter}
 * selection (format).
 * {@code root} is the project root: the file names of source anchors are relative to it (default: the current
 * directory); every source directory is under it.
 * Main API: the record components; {@link #DEFAULT_JAVA_LEVEL}, {@link #DEFAULT_FORMAT}.
 */
public record Options(List<Path> sourceDirs, List<String> classpath, String javaLevel, String format, Path output,
                      Path root) {

    public static final String DEFAULT_JAVA_LEVEL = "21";
    public static final String DEFAULT_FORMAT = "json";
}
