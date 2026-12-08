package newervaine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import newervaine.model.FamixModel;
import newervaine.output.ModelWriter;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Package;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the JSON and MSE writers produce output that can be read back. MSE is imported with Fame's
 * importer into a fresh model; JSON is parsed and checked for the FM3 names and the package name.
 * Collaborators: {@link ExamplePackages}, {@link ModelWriter}.
 */
class WritersTest {

    private static byte[] write(String format) throws IOException {
        FamixModel model = ExamplePackages.parse(ExamplePackages.example("03-generics"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ModelWriter.forFormat(format).write(model.repository(), out);
        return out.toByteArray();
    }

    @Test
    void mseIsReadBackByFame() throws IOException {
        String mse = new String(write("mse"), StandardCharsets.UTF_8);
        FamixModel readBack = new FamixModel();
        readBack.repository().importMSE(mse);
        assertEquals(Map.of("util", false), ExamplePackages.packagesOf(readBack));
        assertEquals(1, readBack.repository().all(Package.class).size());
    }

    @Test
    void jsonIsValidAndUsesFm3Names() throws IOException {
        JsonNode root = new ObjectMapper().readTree(write("json"));
        assertTrue(root.isArray());
        boolean foundPackage = false;
        for (JsonNode element : root) {
            assertTrue(element.get("FM3").asText().startsWith("Famix-Java-Entities."));
            if (element.get("FM3").asText().equals("Famix-Java-Entities.Package")) {
                assertEquals("util", element.get("name").asText());
                foundPackage = true;
            }
        }
        assertTrue(foundPackage);
    }
}
