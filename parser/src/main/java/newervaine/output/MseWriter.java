package newervaine.output;

import ch.akuhn.fame.Repository;
import ch.akuhn.fame.internal.MSEPrinter;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * Purpose: writes a repository as MSE (UTF-8) with Fame's MSE printer, elements streamed in id order ({@link OrderedExporter}).
 * Collaborators: {@link ModelWriter}, Fame {@link Repository}.
 * Main API: {@link #write(Repository, OutputStream)}.
 */
public final class MseWriter implements ModelWriter {

    @Override
    public void write(Repository repository, OutputStream out) throws IOException {
        Writer writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
        // Fame's printer closes the writer when the document ends
        OrderedExporter.export(repository, new MSEPrinter(writer));
    }
}
