package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.Type;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the type rules the five worked examples do not cover, each on a small program: member types of
 * classes and interfaces, Exception detection, interface implicit modifiers, annotation types, enums, the kind
 * of stub types (real kind from the binding, nested packages, nested stub types), primitive stubs, the
 * unnamed package, one entity per type across files, anchors (non-ASCII characters before a type, Javadoc,
 * annotations, several source roots), and what has no anchor.
 * Collaborators: {@link TypeRows}.
 */
class TypeRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String relativePath, String source) throws IOException {
        Path file = dir.resolve(relativePath);
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    /** The rows of the declared (non-stub) types. */
    private static List<String> declared(FamixModel model) {
        List<String> rows = new ArrayList<>(TypeRows.typeRows(model));
        rows.removeIf(row -> row.contains(" stub"));
        return rows;
    }

    private static List<String> stubs(FamixModel model) {
        List<String> rows = new ArrayList<>(TypeRows.typeRows(model));
        rows.removeIf(row -> !row.contains(" stub"));
        return rows;
    }

    /** The expected rows, sorted like {@link TypeRows#typeRows}. */
    private static List<String> rows(String... rows) {
        List<String> sorted = new ArrayList<>(List.of(rows));
        Collections.sort(sorted);
        return sorted;
    }

    @Test
    void memberTypesOfAClassHaveTheEnclosingTypeAsContainer() throws IOException {
        FamixModel model = parse("p/A.java", """
                package p;
                public class A {
                    public static class B { class C { } }
                    private interface I { }
                    protected enum E { X }
                    @interface N { }
                }
                """);
        assertEquals(rows(
                "Class A public | parentPackage=p typeContainer=Package:p",
                "Class B public static | typeContainer=Class:A",
                "Class C package | typeContainer=Class:B",
                "Interface I private static | typeContainer=Class:A", // implicitly static (JLS 9.1.1)
                "Enum E protected | typeContainer=Class:A",
                "AnnotationType N package | annotationTypesContainer=Class:A"), declared(model));
    }

    @Test
    void memberTypesOfAnInterfaceAreImplicitlyPublicAndStatic() throws IOException {
        FamixModel model = parse("p/I.java", """
                package p;
                interface I {
                    class C { }
                    interface J { }
                    enum E { X }
                }
                """);
        assertEquals(rows(
                "Interface I package | parentPackage=p typeContainer=Package:p",
                "Class C public static | typeContainer=Interface:I",
                "Interface J public static | typeContainer=Interface:I",
                "Enum E public | typeContainer=Interface:I"), declared(model));
    }

    @Test
    void exceptionIsAClassWhoseSuperclassChainReachesThrowable() throws IOException {
        FamixModel model = parse("p/X.java", """
                package p;
                class A extends RuntimeException { }
                class B extends A { }
                class T extends Throwable { }
                class Err extends Error { }
                class Plain { }
                abstract class Abs extends Exception { }
                final class Fin extends Abs { }
                """);
        assertEquals(rows(
                "Exception A package | parentPackage=p typeContainer=Package:p",
                "Exception B package | parentPackage=p typeContainer=Package:p",
                "Exception T package | parentPackage=p typeContainer=Package:p",
                "Exception Err package | parentPackage=p typeContainer=Package:p",
                "Class Plain package | parentPackage=p typeContainer=Package:p",
                "Exception Abs package abstract | parentPackage=p typeContainer=Package:p",
                "Exception Fin package final | parentPackage=p typeContainer=Package:p"), declared(model));
        assertTrue(stubs(model).contains("Exception RuntimeException stub | "
                + "parentPackage=java.lang typeContainer=Package:java.lang"));
        assertTrue(stubs(model).contains("Exception Throwable stub | "
                + "parentPackage=java.lang typeContainer=Package:java.lang"));
    }

    @Test
    void enumHasNoParentPackageAndAnImplicitEnumSuperclassStub() throws IOException {
        FamixModel model = parse("p/Day.java", "package p;\npublic enum Day { MON, TUE }\n");
        assertEquals(rows("Enum Day public | typeContainer=Package:p"), declared(model));
        assertEquals(rows("ParametricClass Enum stub | parentPackage=java.lang typeContainer=Package:java.lang",
                "TypeParameter E stub | typeContainer=ParametricClass:Enum"), stubs(model));
    }

    @Test
    void genericTypesAreParametric() throws IOException {
        FamixModel model = parse("p/G.java", """
                package p;
                class C<T> { }
                interface I<T, U> { }
                """);
        assertEquals(rows(
                "ParametricClass C package | parentPackage=p typeContainer=Package:p",
                "ParametricInterface I package | parentPackage=p typeContainer=Package:p",
                "TypeParameter T | typeContainer=ParametricClass:C",
                "TypeParameter T | typeContainer=ParametricInterface:I",
                "TypeParameter U | typeContainer=ParametricInterface:I"), declared(model));
    }

    @Test
    void stubsHaveTheirRealKindAndNestedPackages() throws IOException {
        FamixModel model = parse("p/U.java", """
                package p;
                import java.util.concurrent.TimeUnit;
                import java.util.Map;
                class U {
                    TimeUnit unit;
                    Map.Entry<String, Integer> entry;
                    @Deprecated void m() { }
                    java.util.function.Function<String, Object> f;
                    void n() throws java.io.IOException { }
                }
                """);
        List<String> stubs = stubs(model);
        assertTrue(stubs.contains("Enum TimeUnit stub | typeContainer=Package:java.util.concurrent"), stubs.toString());
        // a nested library type has the enclosing library type as container, a generic one is parametric
        assertTrue(stubs.contains("ParametricInterface Entry stub | typeContainer=ParametricInterface:Map"), stubs.toString());
        assertTrue(stubs.contains("ParametricInterface Map stub | parentPackage=java.util "
                + "typeContainer=Package:java.util"), stubs.toString());
        assertTrue(stubs.contains("AnnotationType Deprecated stub | parentPackage=java.lang "
                + "annotationTypesContainer=Package:java.lang"), stubs.toString());
        assertTrue(stubs.contains("ParametricInterface Function stub | parentPackage=java.util.function "
                + "typeContainer=Package:java.util.function"), stubs.toString());
        assertTrue(stubs.contains("Exception IOException stub | parentPackage=java.io "
                + "typeContainer=Package:java.io"), stubs.toString());
        // the type arguments are referenced too
        assertTrue(stubs.contains("Class Integer stub | parentPackage=java.lang typeContainer=Package:java.lang"));
        assertTrue(stubs.contains("Class Object stub | parentPackage=java.lang typeContainer=Package:java.lang"));
        assertTrue(model.repository().all(Package.class).stream()
                .allMatch(p -> !p.getName().equals("<default-package>")));
        // nothing is stub-less in a stub package: the nested packages are stubs
        for (Package p : model.repository().all(Package.class)) {
            assertEquals(!TypeRows.qualifiedName(p).equals("p"), p.getIsStub(), TypeRows.qualifiedName(p));
        }
    }

    @Test
    void primitiveTypesAreStubsWithoutContainer() throws IOException {
        FamixModel model = parse("p/P.java", """
                package p;
                class P {
                    byte b; short s; int i; long l; char c; float f; double d; boolean z;
                    void v() { }
                    int[] array;
                }
                """);
        Set<String> primitives = new TreeSet<>();
        for (String name : new String[] {"byte", "short", "int", "long", "char", "float", "double", "boolean", "void"}) {
            primitives.add("PrimitiveType " + name + " stub |");
        }
        Set<String> found = new TreeSet<>(TypeRows.typeRows(model));
        found.removeIf(row -> !row.startsWith("PrimitiveType"));
        assertEquals(primitives, found); // one entity per primitive type, arrays give their element type
        assertEquals(9, model.repository().all(org.moosetechnology.model.famix.famixjavaentities.PrimitiveType.class).size());
    }

    @Test
    void aTypeInTheUnnamedPackage() throws IOException {
        FamixModel model = parse("A.java", "public class A { }\n");
        assertEquals(rows("Class A public | parentPackage=<default-package> typeContainer=Package:<default-package>"),
                declared(model));
        assertEquals("A.java", ((IndexedFileAnchor) model.repository().all(
                org.moosetechnology.model.famix.famixjavaentities.Class.class).stream()
                .filter(c -> c.getName().equals("A")).findFirst().get().getSourceAnchor()).getFileName());
    }

    @Test
    void aTypeHasOneEntityAcrossFiles() throws IOException {
        Files.createDirectories(dir.resolve("p"));
        Files.writeString(dir.resolve("p/A.java"), "package p;\nclass A { B b; java.util.List<B> l; }\n");
        Files.writeString(dir.resolve("p/B.java"), "package p;\nclass B { A a; }\n");
        FamixModel model = TypeRows.parse(dir);
        assertEquals(1, model.repository().all(Type.class).stream().filter(t -> t.getName().equals("B")).count());
        assertEquals(rows("A p/A.java 12-48 UTF-8", "B p/B.java 12-27 UTF-8"), TypeRows.anchorRows(model));
        assertEquals(rows("Class A package | parentPackage=p typeContainer=Package:p",
                "Class B package | parentPackage=p typeContainer=Package:p"), declared(model));
    }

    @Test
    void anchorBytesCountUtf8NotChars() throws IOException {
        // "package p;\n" = 11 bytes; "// é€😀\n" = 3 + 2 + 3 + 4 + 1 = 13 bytes; so the class starts at byte 25
        FamixModel model = parse("p/A.java", "package p;\n// é€😀\nclass A { }\n");
        assertEquals(rows("A p/A.java 25-35 UTF-8"), TypeRows.anchorRows(model));
    }

    @Test
    void anchorStartsAtTheFirstModifierOrAnnotationNotAtTheJavadoc() throws IOException {
        FamixModel model = parse("p/A.java", """
                package p;
                /** doc */
                @Deprecated
                public class A { }
                /** doc */
                // comment
                class B { }
                """);
        String text = Files.readString(dir.resolve("p/A.java"));
        int startA = text.indexOf("@Deprecated") + 1;
        int endA = text.indexOf("public class A { }") + "public class A { }".length();
        int startB = text.indexOf("class B") + 1;
        int endB = text.indexOf("class B { }") + "class B { }".length();
        assertEquals(rows("A p/A.java " + startA + "-" + endA + " UTF-8",
                "B p/A.java " + startB + "-" + endB + " UTF-8"), TypeRows.anchorRows(model));
    }

    @Test
    void fileNameIsRelativeToTheProjectRoot() throws IOException {
        Path first = dir.resolve("first");
        Path second = dir.resolve("second");
        Files.createDirectories(first.resolve("a"));
        Files.createDirectories(second.resolve("b/c"));
        Files.writeString(first.resolve("a/A.java"), "package a;\nclass A { }\n");
        Files.writeString(second.resolve("b/c/B.java"), "package b.c;\nclass B { }\n");
        // root above the source roots: their names are part of the file names
        FamixModel above = TypeRows.parseWithRoot(dir, first, second);
        assertEquals(rows("A first/a/A.java 12-22 UTF-8", "B second/b/c/B.java 14-24 UTF-8"),
                TypeRows.anchorRows(above));
        // root = a source root
        FamixModel inside = TypeRows.parseWithRoot(first, first);
        assertEquals(rows("A a/A.java 12-22 UTF-8"), TypeRows.anchorRows(inside));
    }

    @Test
    void stubsAndPackagesHaveNoAnchor() throws IOException {
        FamixModel model = parse("p/A.java", "package p;\nclass A { String s; }\n");
        for (Type type : model.repository().all(Type.class)) {
            assertEquals(!type.getName().equals("A"), type.getSourceAnchor() == null, type.getName());
        }
        for (Package p : model.repository().all(Package.class)) {
            assertNull(p.getSourceAnchor());
        }
        assertEquals(3, model.repository().all(IndexedFileAnchor.class).size()); // A, its attribute s, and the typing of s
    }

    @Test
    void anonymousClassOfAClassIsNamedAfterItsSuperclass() throws IOException {
        FamixModel model = parse("p/A.java", """
                package p;
                class A {
                    Object o = new Object() { };
                    Runnable r = new Runnable() { public void run() { } };
                    Object p = new java.util.ArrayList<String>() { };
                }
                """);
        List<String> rows = declared(model);
        assertTrue(rows.contains("Class _Anonymous(Object) | typeContainer=Method:<Initializer>()"), rows.toString());
        assertTrue(rows.contains("Class _Anonymous(Runnable) | typeContainer=Method:<Initializer>()"), rows.toString());
        assertTrue(rows.contains("Class _Anonymous(ArrayList) | typeContainer=Method:<Initializer>()"), rows.toString());
    }

    @Test
    void recordsHaveNoEntityNorStubAndOneWarningEach() throws IOException {
        java.io.ByteArrayOutputStream err = new java.io.ByteArrayOutputStream();
        java.io.PrintStream saved = System.err;
        FamixModel model;
        try {
            System.setErr(new java.io.PrintStream(err));
            model = parse("p/A.java", """
                    package p;
                    record R(int x) { class Inner { } }
                    class A {
                        R field;
                        void m() { record Local(long l) { } }
                    }
                    """);
        } finally {
            System.setErr(saved);
        }
        assertEquals(rows("Class A package | parentPackage=p typeContainer=Package:p"), declared(model));
        // nothing for R, its members, Local, nor the types used inside them (int, long)
        assertTrue(stubs(model).stream().noneMatch(row -> row.contains(" R ") || row.contains("Inner")
                || row.contains("Local") || row.contains("PrimitiveType int") || row.contains("PrimitiveType long")),
                stubs(model).toString());
        String warnings = err.toString();
        assertEquals(2, warnings.lines().filter(line -> line.contains("is not represented")).count(), warnings);
        assertTrue(warnings.contains("p/A.java:2: record R"), warnings);
        assertTrue(warnings.contains("record Local"), warnings);
    }

    @Test
    void unresolvedTypesGetAStubWithTheKindTheirUseImplies() throws IOException {
        FamixModel model = parse("p/A.java", """
                package p;
                import lib.Imported;
                import lib.sub.Other;
                import lib.Unused;
                public class A extends Base implements Iface, lib.Qual {
                    Imported i; Missing m; lib.pkg.FullyQ f; Other o;
                    void f() throws MyEx {
                        try { throw new Thrown(); } catch (Caught | Caught2 e) { }
                        Object x = new Created();
                    }
                }
                """);
        List<String> found = stubs(model);
        found.removeIf(row -> row.contains("java.lang") || row.startsWith("PrimitiveType"));
        assertEquals(rows(
                "Class Base stub |",
                "Interface Iface stub |",
                "Interface Qual stub | parentPackage=lib typeContainer=Package:lib",
                "Class Imported stub | parentPackage=lib typeContainer=Package:lib",
                "Class Unused stub | parentPackage=lib typeContainer=Package:lib",
                "Class Other stub | parentPackage=lib.sub typeContainer=Package:lib.sub",
                "Class Missing stub |",
                "Class FullyQ stub | parentPackage=lib.pkg typeContainer=Package:lib.pkg",
                "Exception MyEx stub |",
                "Exception Thrown stub |",
                "Exception Caught stub |",
                "Exception Caught2 stub |",
                "Class Created stub |"), found);
        assertEquals(Set.of("p", "lib", "lib.sub", "lib.pkg", "java", "java.lang"),
                model.repository().all(Package.class).stream().map(TypeRows::qualifiedName)
                        .collect(java.util.stream.Collectors.toSet()));
    }

    @Test
    void enumConstantWithABodyIsAnAnonymousClassAnchoredOnTheWholeConstant() throws IOException {
        String text = "package p;\nenum E {\n    /** doc */\n    @Deprecated A { void f() { } },\n    B\n}\n";
        FamixModel model = parse("p/E.java", text);
        assertEquals(rows("Enum E package | typeContainer=Package:p", "Class _Anonymous(E) | typeContainer=Method:<Initializer>()"), declared(model));
        int start = text.indexOf("@Deprecated") + 1;
        int end = text.indexOf("} },") + 3; // the closing brace of the body, 1-based
        assertEquals(rows("E p/E.java 12-" + (text.length() - 1) + " UTF-8",
                "_Anonymous(E) p/E.java " + start + "-" + end + " UTF-8"), TypeRows.anchorRows(model));
    }

    @Test
    void anImportOfASimpleNameIsAnInvalidImportThatNamesTheStubAsWritten() throws IOException {
        // `import Imported;` (no package) is invalid Java that JDT parses: a SimpleName, not a QualifiedName
        FamixModel model = parse("p/A.java", "package p;\nimport Imported;\nclass A extends Imported { }\n");
        assertTrue(stubs(model).contains("Class Imported stub |"), stubs(model).toString());
    }

    @Test
    void anAnonymousClassOfAnUnresolvedTypeIsNamedAfterIt() throws IOException {
        FamixModel model = parse("p/A.java", "package p;\nclass A { Object o = new Missing() { }; }\n");
        assertEquals(rows("Class A package | parentPackage=p typeContainer=Package:p", "Class _Anonymous(Missing) | typeContainer=Method:<Initializer>()"),
                declared(model));
        assertTrue(stubs(model).contains("Class Missing stub |"), stubs(model).toString());
    }

    @Test
    void unresolvedKindDoesNotDependOnTheOrderOfTheUses() throws IOException {
        // X: used as a Class and thrown; Y: used as a Class and implemented; Z: implemented and thrown;
        // W: only imported (Class)
        String classFirst = """
                package p;
                import lib.W;
                class A implements Z, Y {
                    X x; Y y; Z z;
                    void m() throws X, Z { }
                }
                """;
        String exceptionFirst = """
                package p;
                import lib.W;
                class A {
                    void m() throws Z, X { }
                    Z z; Y y; X x;
                }
                class B implements Y, Z { }
                """;
        List<String> expected = rows("Exception X stub |", "Interface Y stub |", "Exception Z stub |",
                "Class W stub | parentPackage=lib typeContainer=Package:lib");
        for (String source : new String[] {classFirst, exceptionFirst}) {
            List<String> found = stubs(parse("p/A.java", source));
            found.removeIf(row -> row.contains("java.lang") || row.startsWith("PrimitiveType"));
            assertEquals(expected, found, source);
        }
    }

    @Test
    void stubTypesNestedInLibraryTypes() throws IOException {
        FamixModel model = parse("p/A.java", "package p;\nclass A { java.util.Map.Entry<String, String> e; Thread.State s; }\n");
        assertEquals(rows(
                "Class Object stub | " + "parentPackage=java.lang typeContainer=Package:java.lang",
                "Class String stub | parentPackage=java.lang typeContainer=Package:java.lang",
                "Class Thread stub | parentPackage=java.lang typeContainer=Package:java.lang",
                "Enum State stub | typeContainer=Class:Thread",
                "ParametricInterface Map stub | parentPackage=java.util typeContainer=Package:java.util",
                "ParametricInterface Entry stub | typeContainer=ParametricInterface:Map",
                "TypeParameter K stub | typeContainer=ParametricInterface:Map",
                "TypeParameter V stub | typeContainer=ParametricInterface:Map",
                "TypeParameter K stub | typeContainer=ParametricInterface:Entry",
                "TypeParameter V stub | typeContainer=ParametricInterface:Entry"), stubs(model));
    }

    @Test
    void anchorEndAfterASurrogatePair() throws IOException {
        // "package p;\n" = 11 bytes, "class A { /*" = 12, the pair = 4, "*/}" = 3: bytes 12 to 30
        FamixModel model = parse("p/A.java", "package p;\nclass A { /*😀*/}\n");
        assertEquals(rows("A p/A.java 12-30 UTF-8"), TypeRows.anchorRows(model));
    }
}
