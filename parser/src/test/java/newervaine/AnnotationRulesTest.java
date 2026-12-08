package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the annotation rules the five worked examples do not cover (docs/entities/AnnotationInstance.md,
 * AnnotationInstanceAttribute.md), each on a small program: marker, single-element and normal forms, several
 * attributes, stub annotation types and elements, enum constants, class literals and arrays as text (no Access, no
 * Reference: Famix#1163), nested annotations skipped, annotations on every kind of entity, on a package
 * ({@code package-info.java}), one instance per declarator, annotations that give nothing.
 * Collaborators: {@link AnnotationRows}, {@link TypeRows}.
 */
class AnnotationRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        return parseFile("p/A.java", source);
    }

    private FamixModel parseFile(String name, String source) throws IOException {
        Path file = dir.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    /** {@code start-end} (bytes from 1, end inclusive) of the first occurrence of {@code text} in an ASCII source. */
    private static String at(String source, String text) {
        int start = source.indexOf(text);
        assertTrue(start >= 0, text);
        return (start + 1) + "-" + (start + text.length());
    }

    private static String anchored(String row, String source, String text) {
        return row + " p/A.java " + at(source, text) + " UTF-8";
    }

    @Test
    void markerAnnotationHasNoAttributeAndTheWholeAnnotationAsAnchor() throws IOException {
        String source = """
                package p;
                @interface M { }
                class A {
                    @M void m() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@M on Method A.m()"), AnnotationRows.instances(model));
        assertEquals(List.of(), AnnotationRows.attributes(model));
        assertEquals(List.of(anchored("@M on Method A.m()", source, "@M")), AnnotationRows.anchorRows(model));
    }

    @Test
    void singleElementFormIsTheElementValue() throws IOException {
        String source = """
                package p;
                @interface Q { int value(); }
                class A {
                    @Q(5) void m() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Q on Method A.m() | value=5"), AnnotationRows.attributes(model));
        // the annotation is the whole @Q(5); the attribute is the value alone
        assertEquals(List.of(
                anchored("@Q on Method A.m()", source, "@Q(5)"),
                anchored("@Q on Method A.m() | value=5", source, "5)").replaceFirst("(\\d+)-\\d+ UTF", "$1-$1 UTF")),
                AnnotationRows.anchorRows(model));
    }

    @Test
    void severalAttributesGiveOneInstanceAttributePerPairAnchoredOnThePair() throws IOException {
        String source = """
                package p;
                @interface Q { int a(); String b(); char c(); }
                class A {
                    @Q(a = 1, b = "s;", c = 'x') void m() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Q on Method A.m() | a=1", "@Q on Method A.m() | b=\"s;\"",
                "@Q on Method A.m() | c='x'"), AnnotationRows.attributes(model));
        assertEquals(List.of(
                anchored("@Q on Method A.m()", source, "@Q(a = 1, b = \"s;\", c = 'x')"),
                anchored("@Q on Method A.m() | a=1", source, "a = 1"),
                anchored("@Q on Method A.m() | b=\"s;\"", source, "b = \"s;\""),
                anchored("@Q on Method A.m() | c='x'", source, "c = 'x'")), AnnotationRows.anchorRows(model));
    }

    @Test
    void libraryAnnotationsAndTheirElementsAreStubs() throws IOException {
        String source = """
                package p;
                class A {
                    @Override @Deprecated public String toString() { return ""; }
                    @SuppressWarnings("unchecked") void m() { }
                    @SuppressWarnings(value = "x") void n() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Deprecated(stub) on Method A.toString()", "@Override(stub) on Method A.toString()",
                "@SuppressWarnings(stub) on Method A.m()", "@SuppressWarnings(stub) on Method A.n()"),
                AnnotationRows.instances(model));
        assertEquals(List.of("@SuppressWarnings(stub) on Method A.m() | value(stub)=\"unchecked\"",
                "@SuppressWarnings(stub) on Method A.n() | value(stub)=\"x\""), AnnotationRows.attributes(model));
        // one stub element, in the one stub annotation type
        assertEquals(1, model.repository().all(org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute.class)
                .stream().filter(each -> each.getName().equals("value")).count());
    }

    @Test
    void enumConstantsClassLiteralsAndArraysAreTheirSourceTextWithoutAccessOrReference() throws IOException {
        String source = """
                package p;
                import java.lang.annotation.*;
                @Retention(RetentionPolicy.RUNTIME)
                @Target({ElementType.METHOD, ElementType.TYPE})
                @interface Q { Class<?> type() default Object.class; }
                class A {
                    @Q(type = String.class) void m() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Q on Method A.m() | type=String.class",
                "@Retention(stub) on AnnotationType Q | value(stub)=RetentionPolicy.RUNTIME",
                "@Target(stub) on AnnotationType Q | value(stub)={ElementType.METHOD, ElementType.TYPE}"),
                AnnotationRows.attributes(model));
        assertEquals(List.of(), AssociationRows.rows(model).stream()
                .filter(row -> row.startsWith("Access") || row.startsWith("Reference")).toList());
    }

    @Test
    void nestedAnnotationsAreNotRepresented() throws IOException {
        String source = """
                package p;
                @interface B { int x() default 0; }
                @interface A2 { B b(); B[] bs() default {}; int n() default 0; }
                class A {
                    @A2(b = @B(x = 1), bs = {@B, @B(x = 2)}, n = 3) void m() { }
                }
                """;
        var model = parse(source);
        // no instance for the @B inside @A2, no attribute holding one (nor the array that holds some)
        assertEquals(List.of("@A2 on Method A.m()"), AnnotationRows.instances(model));
        assertEquals(List.of("@A2 on Method A.m() | n=3"), AnnotationRows.attributes(model));
    }

    @Test
    void annotationsOnParametersLocalVariablesEnumValuesAndEveryDeclaration() throws IOException {
        String source = """
                package p;
                @interface M { }
                @M enum E { @M ONE, TWO }
                @M interface I { @M int K = 1; }
                @M @interface Q { @M int v(); }
                @M class A {
                    @M int f;
                    @M A() { }
                    void m(@M int p) {
                        @M int local = 1;
                        try { } catch (@M RuntimeException e) { }
                        for (@M int i = 0; i < 1; i++) { }
                        java.util.function.IntUnaryOperator op = (@M int x) -> x;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@M on AnnotationType Q", "@M on Attribute A.f", "@M on Attribute I.K",
                "@M on Class A", "@M on Enum E", "@M on EnumValue E.ONE", "@M on Interface I",
                "@M on LocalVariable A.m(int).e", "@M on LocalVariable A.m(int).i", "@M on LocalVariable A.m(int).local",
                "@M on LocalVariable A.m(int).x", "@M on Method A.A()", "@M on Parameter A.m(int).p",
                "@M on AnnotationTypeAttribute Q.v").stream().sorted().toList(), AnnotationRows.instances(model));
    }

    @Test
    void aDeclarationOfSeveralVariablesGivesOneInstancePerVariable() throws IOException {
        String source = """
                package p;
                @interface M { }
                class A {
                    @M int a, b;
                    void m() { @M int x, y; }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@M on Attribute A.a", "@M on Attribute A.b", "@M on LocalVariable A.m().x",
                "@M on LocalVariable A.m().y"), AnnotationRows.instances(model));
        // one annotation in the source: both instances have its range
        assertEquals(List.of(anchored("@M on Attribute A.a", source, "@M"), anchored("@M on Attribute A.b", source, "@M"),
                anchored("@M on LocalVariable A.m().x", source, "@M int x").replaceFirst("-\\d+ UTF", "-" + (source.indexOf("@M int x") + 2) + " UTF"),
                anchored("@M on LocalVariable A.m().y", source, "@M int x").replaceFirst("-\\d+ UTF", "-" + (source.indexOf("@M int x") + 2) + " UTF")),
                AnnotationRows.anchorRows(model));
    }

    @Test
    void packageInfoAnnotatesThePackage() throws IOException {
        parseFile("p/A.java", "package p;\nclass A { }\n");
        String source = "@Deprecated\npackage p;\n";
        var model = parseFile("p/package-info.java", source);
        assertEquals(List.of("@Deprecated(stub) on Package p"), AnnotationRows.instances(model));
        assertEquals(List.of("@Deprecated(stub) on Package p p/package-info.java 1-11 UTF-8"),
                AnnotationRows.anchorRows(model));
    }

    @Test
    void typeUsesGiveNothing() throws IOException {
        String source = """
                package p;
                import java.util.List;
                @interface T { }
                class A<@T X> {
                    List<@T String> list;
                }
                """;
        var model = parse(source);
        assertEquals(List.of(), AnnotationRows.instances(model));
    }

    @Test
    void unresolvedAnnotationTypesAreStubAnnotationTypesWithStubElements() throws IOException {
        String source = """
                package p;
                import lib.Imported;
                class A {
                    @Missing void a() { }
                    @Imported(5) void b() { }
                    @lib.pkg.Qual(x = 1, y = "s") void c() { }
                    @Imported(x = @Missing) void d() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Imported(stub) on Method A.b()", "@Imported(stub) on Method A.d()",
                "@Missing(stub) on Method A.a()", "@Qual(stub) on Method A.c()"), AnnotationRows.instances(model));
        assertEquals(List.of("@Imported(stub) on Method A.b() | value(stub)=5",
                "@Qual(stub) on Method A.c() | x(stub)=1", "@Qual(stub) on Method A.c() | y(stub)=\"s\""),
                AnnotationRows.attributes(model));
        var types = new java.util.TreeSet<String>();
        model.repository().all(org.moosetechnology.model.famix.famixjavaentities.AnnotationType.class)
                .forEach(each -> types.add(TypeRows.row(each)));
        assertEquals(java.util.Set.of(
                "AnnotationType Imported stub | parentPackage=lib annotationTypesContainer=Package:lib typeContainer=Package:lib",
                "AnnotationType Missing stub |",
                "AnnotationType Qual stub | parentPackage=lib.pkg annotationTypesContainer=Package:lib.pkg typeContainer=Package:lib.pkg"),
                types);
        // no other stub for them: one entity per name, even if also used as a class
        assertEquals(1, model.repository().all(org.moosetechnology.model.famix.famixjavaentities.AnnotationTypeAttribute.class)
                .stream().filter(each -> each.getName().equals("value")).count());
        assertEquals(List.of(anchored("@Missing on Method A.a()", source, "@Missing").replace("@Missing on", "@Missing(stub) on")),
                AnnotationRows.anchorRows(model).stream().filter(row -> row.startsWith("@Missing")).toList());
    }

    @Test
    void invalidSourceGivesTheInstanceButNoAttributeForAnElementThatDoesNotExist() throws IOException {
        // the parser goes on after source errors: @Q(5) has no element `value`, `b` is not an element of Q
        String source = """
                package p;
                @interface Q { int a(); }
                class A {
                    @Q(5) void m() { }
                    @Q(a = 1, b = 2) void n() { }
                }
                """;
        var model = parse(source);
        assertEquals(List.of("@Q on Method A.m()", "@Q on Method A.n()"), AnnotationRows.instances(model));
        assertEquals(List.of("@Q on Method A.n() | a=1"), AnnotationRows.attributes(model));
    }
}
