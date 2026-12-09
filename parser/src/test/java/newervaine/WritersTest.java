package newervaine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ch.akuhn.fame.Repository;
import newervaine.model.FamixModel;
import newervaine.output.ModelWriter;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.SourceLanguage;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the JSON and MSE writers produce output that can be read back. MSE is imported with Fame's
 * importer into a bare repository with the metamodel; JSON is parsed and  checked for the FM3 names and the package name.
 * Output is deterministic: two runs on the same input give the same bytes (Fame exports false booleans as
 * absent, so isStub=false is not in the output; Moose reads absence as false).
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
        Repository readBack = new Repository(FamixModel.metamodel());
        readBack.importMSE(mse);
        // util (analysed), java, lang (java.lang) and util (java.util): the last three are stubs
        assertEquals(4, readBack.all(Package.class).size());
        assertEquals(2, readBack.all(Package.class).stream().filter(p -> p.getName().equals("util")).count());
        assertEquals(1, readBack.all(SourceLanguage.class).size());
    }

    @Test
    void sameInputGivesIdenticalOutput() throws IOException {
        for (String format : new String[] {"json", "mse"}) {
            assertArrayEquals(write(format), write(format), format);
        }
    }

    @Test
    void jsonIsValidAndUsesFm3Names() throws IOException {
        JsonNode root = new ObjectMapper().readTree(write("json"));
        assertTrue(root.isArray());
        boolean foundPackage = false;
        boolean foundStubType = false;
        for (JsonNode element : root) {
            assertTrue(element.get("FM3").asText().startsWith("Famix-Java-Entities."));
            if (element.get("FM3").asText().equals("Famix-Java-Entities.Package")) {
                foundPackage |= element.get("name").asText().equals("util");
            }
            foundStubType |= element.get("FM3").asText().equals("Famix-Java-Entities.ParametricInterface")
                    && element.get("isStub").asBoolean();
        }
        assertTrue(foundPackage);
        assertTrue(foundStubType);
    }

    private static final String COMMENT = "/* line one\n\ttabbed \"quoted\" back\\slash\r\nline three */";

    private static FamixModel modelWithMultiLineComment(java.nio.file.Path dir) throws IOException {
        java.nio.file.Path file = dir.resolve("p/A.java");
        java.nio.file.Files.createDirectories(file.getParent());
        java.nio.file.Files.writeString(file, "package p;\n" + COMMENT + "\nclass A { }\n");
        return TypeRows.parse(dir);
    }

    @Test
    void jsonEscapesNewlinesAndTabsOfValuesForAStrictParser(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)
            throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ModelWriter.forFormat("json").write(modelWithMultiLineComment(dir).repository(), out);
        // Jackson rejects an unescaped control character in a string by default
        JsonNode root = new ObjectMapper().readTree(out.toByteArray());
        int comments = 0;
        java.util.Set<Integer> anchored = new java.util.HashSet<>();
        for (JsonNode element : root) {
            if (element.get("FM3").asText().equals("Famix-Java-Entities.Comment")) {
                comments++;
                assertNull(element.get("content"));
                anchored.add(element.get("id").asInt());
            }
        }
        assertEquals(1, comments);
        // the comment's text is its anchor's: the anchor is there, pointing at the comment
        assertTrue(java.util.stream.StreamSupport.stream(root.spliterator(), false)
                .anyMatch(element -> element.get("FM3").asText().equals("Famix-Java-Entities.IndexedFileAnchor")
                        && anchored.contains(element.get("element").get("ref").asInt())));
    }

    @Test
    void mseKeepsTheMultiLineCommentAsItIs(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ModelWriter.forFormat("mse").write(modelWithMultiLineComment(dir).repository(), out);
        Repository readBack = new Repository(FamixModel.metamodel());
        readBack.importMSE(out.toString(StandardCharsets.UTF_8));
        var comments = readBack.all(org.moosetechnology.model.famix.famixjavaentities.Comment.class);
        assertEquals(1, comments.size());
        var comment = comments.iterator().next();
        assertNull(comment.getContent());
        assertNotNull(comment.getSourceAnchor());
    }
}
