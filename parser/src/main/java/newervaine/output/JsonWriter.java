package newervaine.output;

import ch.akuhn.fame.Repository;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * Purpose: writes a repository as JSON (UTF-8) with Fame's JSON exporter.
 * Collaborators: {@link ModelWriter}, Fame {@link Repository}.
 * Main API: {@link #write(Repository, OutputStream)}.
 */
public final class JsonWriter implements ModelWriter {

    @Override
    public void write(Repository repository, OutputStream out) throws IOException {
        Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
        // Fame closes the writer when done
        repository.exportJSON(writer);
    }
}
