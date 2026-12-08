package newervaine.output;

import ch.akuhn.fame.Repository;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Purpose: writes a model repository to a stream in one output format.
 * Collaborators: {@link JsonWriter}, {@link MseWriter}; {@link newervaine.Main} picks one with {@link #forFormat}.
 * {@code write} closes the given stream: Fame's exporters close what they are given.
 * Main API: {@link #write(Repository, OutputStream)}, {@link #forFormat(String)}. To add a format (e.g. msgpack):
 * implement this interface and add it to {@code forFormat}.
 */
public interface ModelWriter {

    void write(Repository repository, OutputStream out) throws IOException;

    static ModelWriter forFormat(String format) {
        return switch (format) {
            case "json" -> new JsonWriter();
            case "mse" -> new MseWriter();
            default -> throw new IllegalArgumentException("unknown format " + format + " (json or mse)");
        };
    }
}
