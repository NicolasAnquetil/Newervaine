package newervaine.verveinej;

import newervaine.Main;
import newervaine.model.FamixModel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Configuration (#64). VerveineJ's command line options that
 * have an equivalent here (`--source`, `--classpath`, `--format`, `--output`, `--root`) are tested through
 * {@link Main#main}; an option that only changes what is built (`-alllocals`, `-commenttext`, `-anchor`) has no
 * equivalent: the behaviour it switches on is the only one (README, members and variables; annotations and comments),
 * and its tests run without the option. The tests of options and internals that VerveineJ alone has are disabled.
 * Collaborators: {@link VerveineJModel}, {@link Main}.
 */
class VerveineJConfigurationTest {

    /** The directory of the single file VerveineJ's tests give to the command line (`--source` takes a directory). */
    private static final String NODE_DIRECTORY = VerveineJModel.RESOURCES.resolve("LANModel/moose/lan").toString();

    @TempDir
    Path temp;

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

    private static String nameOf(Object entity) {
        return ((TNamedEntity) entity).getName();
    }

    /** The text of the anchor of a comment: its UTF-8 bytes (from 1, inclusive) of its file, at the same path under the resources. */
    private static String anchorText(Comment comment) {
        IndexedFileAnchor anchor = (IndexedFileAnchor) comment.getSourceAnchor();
        try {
            byte[] bytes = Files.readAllBytes(RESOURCES.resolve(anchor.getFileName()));
            return new String(bytes, anchor.getStartPos().intValue() - 1,
                anchor.getEndPos().intValue() - anchor.getStartPos().intValue() + 1,
                    java.nio.charset.StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private void run(String... arguments) throws IOException {
        Main.main(arguments);
    }

    @Test
    void testChangeOutputFilePath() throws IOException {
        Path other = temp.resolve("other_output.json");
        assertFalse(Files.exists(other));

        run("--output", other.toString(), "--source", NODE_DIRECTORY);

        // there is no default output file (`--output` is required): nothing is written in the working directory
        assertTrue(Files.exists(other));
        assertFalse(Files.exists(Path.of("output.json")));
    }

    @Test
    void testValidMSEFormat() throws IOException {
        Path output = temp.resolve("output.mse");

        run("--format", "mse", "--output", output.toString(), "--source", NODE_DIRECTORY);

        // very crude, as in VerveineJ: JSON files start with "[{" while MSE files start with "("
        assertEquals('(', Files.readString(output).charAt(0));
    }

    @Test
    void testChangeOutputFormat() throws IOException {
        Path mse = temp.resolve("output.mse");
        Path json = temp.resolve("output.json");

        run("--format", "mse", "--output", mse.toString(), "--source", NODE_DIRECTORY);

        assertTrue(Files.exists(mse));
        assertFalse(Files.exists(json));
    }

    @Test
    @Disabled("not applicable: VerveineJ's default is to build no local variable unless -alllocals is given; here "
            + "every local variable is built (README, members and variables), see testAlllocals")
    void testNotAlllocals() {
    }

    @Test
    void testAlllocals() {
        // without option: all the local variables are built
        // note: ReadException.java is needed to resolve the lire() method
        FamixModel model = parse(List.of("exceptions/ReadClient.java", "exceptions/ReadException.java"));
        assertEquals(5, all(model, LocalVariable.class).size()); // lire().nom ; lire().num ; lire().e ; lire().c ; lire().i

        int accessReadClient = 0;
        int accessLire = 0;
        int accessSetNum = 0;
        int accessGetNum = 0;
        int accessSetNom = 0;
        int accessGetNom = 0;
        for (Access access : all(model, Access.class)) {
            switch (nameOf(access.getAccessor())) {
                case "ReadClient" -> accessReadClient++;
                case "lire" -> accessLire++;
                case "getNum" -> accessGetNum++;
                case "setNum" -> accessSetNum++;
                case "getNom" -> accessGetNom++;
                case "setNom" -> accessSetNom++;
                default -> fail("Unknown accessor name: " + nameOf(access.getAccessor()));
            }
        }
        assertEquals(4, accessReadClient);
        assertEquals(20, accessLire);
        assertEquals(1, accessGetNum);
        assertEquals(3, accessSetNum);
        assertEquals(1, accessGetNom);
        assertEquals(3, accessSetNom);
    }

    @Test
    void testAlllocalsKeepsControlFlowVariableTypes() {
        FamixModel model = parse("ad_hoc/ControlFlowVariables.java");
        LocalVariable index = detect(model, LocalVariable.class, "i");
        LocalVariable exception = detect(model, LocalVariable.class, "e");
        assertNotNull(index.getDeclaredType());
        assertNotNull(exception.getDeclaredType());
        assertEquals("int", index.getDeclaredType().getName());
        assertEquals("Exception", exception.getDeclaredType().getName());
    }

    @Test
    void testUnresolvedTypeStubsAreContainedByPackage() {
        FamixModel model = parse("missing_dependencies/UnresolvedTypes.java");
        boolean foundList = false;
        boolean foundArrayList = false;
        for (Type type : all(model, Type.class)) {
            if (type.getName().equals("List") || type.getName().equals("ArrayList")) {
                assertTrue(type.getIsStub());
                // VerveineJ put them in the default package; the file has no import and the types are written by their
                // simple name: no package and no container (README, types and stubs, unresolved types)
                assertNull(type.getTypeContainer());
                foundList |= type.getName().equals("List");
                foundArrayList |= type.getName().equals("ArrayList");
            }
        }
        assertTrue(foundList);
        assertTrue(foundArrayList);
    }

    @Test
    @Disabled("not applicable: VerveineJ's -encoding option; the sources are read as UTF-8")
    void testEncodingUTF8() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -encoding option")
    void testEncodingMissing() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -encoding option")
    void testEncodingWrong() {
    }

    @Test
    void testModuleRootUsesParentAsJDTSourcePath() {
        // VerveineJ also checked the source path its options compute (`modules/flat`), an internal of its options
        FamixModel model = parse("modules/flat/module.one");
        assertNotNull(detect(model, Class.class, "One"));
    }

    @Test
    void testOpenJDKModuleRootUsesModulesDirectoryAsJDTSourcePath() {
        FamixModel model = parse("modules/openjdk-src/java.one/share/classes");
        assertNotNull(detect(model, Class.class, "OpenJDKOne"));
    }

    @Test
    @Disabled("not applicable: VerveineJ's parser internals (verifyJDTParsedSources)")
    void testParseFailsWhenJDTAcceptsNoSelectedSources() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's lenient mode (handleJDTFailure)")
    void testLenientParseExportsAcceptedASTsAfterJDTFailure() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -strict option")
    void testStrictParseFailsAfterJDTFailure() {
    }

    @Test
    void testCommentsAnchorWithoutOption() {
        FamixModel model = parse("comments/ClassWithComments.java");
        assertEquals(16, all(model, Comment.class).size());
        for (Comment comment : all(model, Comment.class)) {
            assertNotNull(comment.getSourceAnchor());
            // VerveineJ expected no content without -commenttext; its content is never written: Moose 14 has no such
            // property, the text is the anchor's (README, annotations and comments, #68)
            assertNull(comment.getContent());
        }
    }

    @Test
    void testCommentsTextWithOption() {
        FamixModel model = parse("comments/ClassWithComments.java");
        assertEquals(16, all(model, Comment.class).size());
        for (Comment comment : all(model, Comment.class)) {
            // VerveineJ expected no source anchor with -commenttext (anchor or text) and its content; the anchor is
            // always set, the content never: Moose 14 has no such property, the text is the anchor's (README,
            // annotations and comments, #68)
            assertNotNull(comment.getSourceAnchor());
            assertNull(comment.getContent());
            String text = anchorText(comment);
            assertTrue(text.length() > 10); // none of the comments have less than 20 characters
            assertEquals('/', text.charAt(0));
        }
    }

    @Test
    void testClassDeclsInExpr() {
        FamixModel model = parse("ad_hoc/SpecialLocalVarDecls.java");
        List<LocalVariable> variables = all(model, LocalVariable.class);
        assertEquals(3, variables.size());
        LocalVariable first = null;
        LocalVariable second = null;
        LocalVariable third = null;
        for (LocalVariable variable : variables) {
            switch (variable.getName()) {
                case "firstVar" -> first = variable;
                case "secondVar" -> second = variable;
                case "thirdVar" -> third = variable;
                default -> fail("Unknown variable " + variable.getName());
            }
        }
        assertNotNull(first);
        assertNotNull(second);
        assertNotNull(third);
        assertEquals(2, first.getIncomingAccesses().size());
        assertEquals(3, second.getIncomingAccesses().size());
        assertEquals(4, third.getIncomingAccesses().size());

        List<Parameter> parameters = all(model, Parameter.class);
        assertEquals(3, parameters.size());
        Parameter param1 = null;
        Parameter param2 = null;
        for (Parameter parameter : parameters) {
            if (parameter.getName().equals("param1")) {
                param1 = parameter;
            } else if (parameter.getName().equals("param2")) {
                param2 = parameter;
            }
        }
        assertNotNull(param1);
        assertNotNull(param2);
        assertNotNull(param1.getParentBehaviouralEntity());
        assertNotNull(param2.getParentBehaviouralEntity());
    }

    @Test
    void testAlllocalsAndInitializerAndField() {
        FamixModel model = parse("ad_hoc/SpecialLocalVarDecls.java");
        assertEquals(3, all(model, Attribute.class).size()); // aField, anonymousListField, System.out
    }

    @Test
    void testAnchorsAssoc() {
        // VerveineJ's `-anchor assoc` (anchors on the associations) is always on; `-cp LANModel/` is `--classpath`
        FamixModel model = parse(List.of("LANModel/moose/lan/server/PrintServer.java"), "LANModel");

        Attribute printer = detect(model, Attribute.class, "printer");
        assertNotNull(printer);
        assertEquals(2, printer.getIncomingAccesses().size());
        for (TAccess access : printer.getIncomingAccesses()) {
            SourceAnchor anchor = (SourceAnchor) ((Access) access).getSourceAnchor();
            assertNotNull(anchor);
            assertEquals(IndexedFileAnchor.class, anchor.getClass());
            int start = ((IndexedFileAnchor) anchor).getStartPos().intValue();
            int end = ((IndexedFileAnchor) anchor).getEndPos().intValue();
            // VerveineJ anchored `this.printer` (584-595 and 980-991); the anchor of an Access is the variable name at the
            // use, `printer` (README, behavioural associations, Access)
            assertTrue(start == 589 || start == 985, "wrong startPos for Access: " + start);
            assertTrue(end == 595 || end == 991, "wrong endPos for Access: " + end);
        }

        Interface printerInterface = detect(model, Interface.class, "IPrinter");
        assertNotNull(printerInterface);
        Method print = (Method) firstOf(printerInterface.getMethods()); // first (and sole) method
        assertNotNull(print);
        assertEquals("print", print.getName());
        assertEquals(1, print.getIncomingInvocations().size());
        Invocation invocation = (Invocation) firstOf(print.getIncomingInvocations());
        SourceAnchor anchor = (SourceAnchor) invocation.getSourceAnchor();
        assertNotNull(anchor);
        assertEquals(IndexedFileAnchor.class, anchor.getClass());
        assertEquals(980, ((IndexedFileAnchor) anchor).getStartPos());
        assertEquals(1061, ((IndexedFileAnchor) anchor).getEndPos());
    }

    @Test
    @Disabled("not applicable: VerveineJ's -excludepath option")
    void testExcludepath() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -i (incremental) option")
    void testFormatAndIncrementalIncompatibility() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -strict option")
    void testStrictModeIsFalseByDefault() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -strict option")
    void testStrictModeTrueWhenSet() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -useMissingPackage option")
    void testUseMissingPackageModeIsFalseByDefault() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -useMissingPackage option")
    void testUseMissingPackageModeTrueWhenSet() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -useMissingPackage option and its StubMethodContainer class")
    void testStubsAreClassifiedInMissingPackageWhenUseMissingPackageOptionIsActivated() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's StubMethodContainer class (a stub method has its stub class here)")
    void testStubsAreClassifiedInDefaultPackageWhenUseMissingPackageOptionIsDeactivated() {
    }

    @Test
    @Disabled("not applicable: VerveineJ's -useMissingPackage option and its StubMethodContainer class")
    void testNoDuplicatedStubContainersAreCreated() {
    }
}
