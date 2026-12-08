package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the member and variable rules the five worked examples do not cover, each on a small program:
 * attributes per declarator, both {@code <Initializer>}s and the initialization blocks, implicit modifiers of
 * interface members, the default kind, signatures (varargs, arrays, generics), catch and lambda parameters,
 * {@code this} / {@code super} on their first occurrence, stub methods and attributes (signature, isClassSide, one
 * entity for all the uses), the container of local and anonymous classes, enum values, annotation type attributes,
 * modifiers and anchors (Javadoc, annotations).
 * Collaborators: {@link MemberRows}, {@link TypeRows}.
 */
class MemberRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    private static List<String> declared(FamixModel model) {
        List<String> rows = new ArrayList<>(MemberRows.rows(model));
        rows.removeIf(row -> row.contains(" stub"));
        return rows;
    }

    private static List<String> stubs(FamixModel model) {
        List<String> rows = new ArrayList<>(MemberRows.rows(model));
        rows.removeIf(row -> !row.contains(" stub"));
        return rows;
    }

    private static List<String> sorted(String... rows) {
        List<String> sorted = new ArrayList<>(List.of(rows));
        Collections.sort(sorted);
        return sorted;
    }

    /** {@code start-end} (bytes from 1, end inclusive) of the first occurrence of {@code text} in an ASCII source. */
    private static String at(String source, String text) {
        int start = source.indexOf(text);
        assertTrue(start >= 0, text);
        return (start + 1) + "-" + (start + text.length());
    }

    /** The anchor row of an entity: its key and the position of {@code text}. */
    private static String anchor(String source, String key, String text) {
        return key + " p/A.java " + at(source, text) + " UTF-8";
    }

    /** The anchor row of an entity: its key and the position of the first {@code length} chars of {@code text}. */
    private static String anchorPrefix(String source, String key, String text, int length) {
        int start = source.indexOf(text);
        assertTrue(start >= 0, text);
        return key + " p/A.java " + (start + 1) + "-" + (start + length) + " UTF-8";
    }

    private static List<String> anchors(FamixModel model, String... keyPrefixes) {
        List<String> rows = new ArrayList<>(MemberRows.anchorRows(model));
        rows.removeIf(row -> List.of(keyPrefixes).stream().noneMatch(row::startsWith));
        return rows;
    }


    @Test
    void anAttributePerDeclaratorAndNoDefaultConstructor() throws IOException {
        String source = """
                package p;
                class A {
                    private int a, b;
                    static final int c = 1, d;
                    transient Object t;
                    volatile boolean v;
                }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "Attribute A.a | private",
                "Attribute A.b | private",
                "Attribute A.c | package final static",
                "Attribute A.d | package final static",
                "Attribute A.t | package transient",
                "Attribute A.v | package volatile",
                "Initializer A.<Initializer>() | name=<Initializer> static"), declared(model)); // no A() in the model
        // one anchor per declarator: the declaration up to the declarator, the last one up to the ';'
        assertEquals(sorted(
                anchor(source, "Attribute A.a", "private int a"),
                anchor(source, "Attribute A.b", "private int a, b;"),
                anchor(source, "Attribute A.c", "static final int c = 1"),
                anchor(source, "Attribute A.d", "static final int c = 1, d;"),
                anchor(source, "Attribute A.t", "transient Object t;"),
                anchor(source, "Attribute A.v", "volatile boolean v;")), anchors(model, "Attribute"));
    }

    @Test
    void bothInitializersOnlyWhenAFieldHasAnInitializerOfThatKind() throws IOException {
        FamixModel both = parse("package p;\nclass A { static int s = 1; int x = 2; int y; }\n");
        assertEquals(sorted(
                "Initializer A.<Initializer>() | name=<Initializer> static",
                "Initializer A.<Initializer>() | name=<Initializer>"),
                declared(both).stream().filter(row -> row.startsWith("Initializer")).toList());
        // no anchor and no visibility on <Initializer>
        assertEquals(List.of(), anchors(both, "Initializer"));

        FamixModel staticOnly = parse("package p;\nclass A { static int s = 1; int y; }\n");
        assertEquals(List.of("Initializer A.<Initializer>() | name=<Initializer> static"),
                declared(staticOnly).stream().filter(row -> row.startsWith("Initializer")).toList());

        FamixModel instanceOnly = parse("package p;\nclass A { int x = 1; static int s; }\n");
        assertEquals(List.of("Initializer A.<Initializer>() | name=<Initializer>"),
                declared(instanceOnly).stream().filter(row -> row.startsWith("Initializer")).toList());

        FamixModel none = parse("package p;\nclass A { int x; static int s; }\n");
        assertEquals(List.of(), declared(none).stream().filter(row -> row.startsWith("Initializer")).toList());
    }

    @Test
    void anInitializationBlockIsAnInitializerAnchoredOnTheBlock() throws IOException {
        String source = """
                package p;
                class A {
                    static int s = 1;
                    static { s++; }
                    { s--; }
                    { s = 0; }
                }
                """;
        FamixModel model = parse(source);
        // one entity per block, besides the <Initializer> of the field initializers (static here)
        assertEquals(sorted(
                "Initializer A.<Initializer>() | name=<Initializer> static",
                "Initializer A.<Initializer>() | name=<Initializer> static block",
                "Initializer A.<Initializer>() | name=<Initializer> block",
                "Initializer A.<Initializer>() | name=<Initializer> block",
                "Attribute A.s | package static"), declared(model));
        assertEquals(sorted(
                anchor(source, "Initializer A.<Initializer>()", "static { s++; }"),
                anchor(source, "Initializer A.<Initializer>()", "{ s--; }"),
                anchor(source, "Initializer A.<Initializer>()", "{ s = 0; }")), anchors(model, "Initializer"));
    }

    @Test
    void interfaceMembersAreImplicitlyPublicAndFieldsStaticFinal() throws IOException {
        FamixModel model = parse("""
                package p;
                interface I {
                    int MAX = 10;
                    void a();
                    default void d() { }
                    static void s() { }
                    private void q() { }
                }
                """);
        assertEquals(sorted(
                "Attribute I.MAX | public final static",
                "Method I.a() | name=a public abstract",
                "Method I.d() | name=d public kind=default",
                "Method I.s() | name=s public static",
                "Method I.q() | name=q private",
                "Initializer I.<Initializer>() | name=<Initializer> static"), declared(model));
    }

    @Test
    void classMethodModifiers() throws IOException {
        FamixModel model = parse("""
                package p;
                abstract class A {
                    protected abstract void a();
                    public final void f() { }
                    static synchronized void g() { }
                    private void h() { }
                }
                """);
        assertEquals(sorted(
                "Method A.a() | name=a protected abstract",
                "Method A.f() | name=f public final",
                "Method A.g() | name=g package static synchronized",
                "Method A.h() | name=h private"), declared(model));
    }

    @Test
    void signaturesWriteSimpleNamesVarargsArraysAndGenerics() throws IOException {
        FamixModel model = parse("""
                package p;
                import java.util.List;
                import java.util.Map;
                class A<E> {
                    A(int a, String b) { }
                    void v(int... a) { }
                    void w(String first, Object... rest) { }
                    void arr(String[] a, int[][] b) { }
                    void gen(List<String> l, Map<String, List<Integer>> m, java.util.Set<E> s) { }
                    void wild(List<? extends Number> a, List<? super Integer> b, List<?> c) { }
                    <T> T pick(T t, E e) { return t; }
                }
                """);
        assertEquals(sorted(
                "Method A.A(int, String) | name=A package",
                "Method A.v(int...) | name=v package",
                "Method A.w(String, Object...) | name=w package",
                "Method A.arr(String[], int[][]) | name=arr package",
                "Method A.gen(List<String>, Map<String, List<Integer>>, Set<E>) | name=gen package",
                "Method A.wild(List<? extends Number>, List<? super Integer>, List<?>) | name=wild package",
                "ParametricMethod A.pick(T, E) | name=pick package"),
                declared(model).stream().filter(row -> !row.startsWith("Parameter")).toList());
    }

    @Test
    void finalParametersAndLocalVariables() throws IOException {
        String source = """
                package p;
                class A {
                    void m(final int p, String... q) {
                        final int l = 1, k = 2;
                        var v = l;
                    }
                }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "Method A.m(int, String...) | name=m package",
                "Parameter A.m(int, String...).p | final",
                "Parameter A.m(int, String...).q |",
                "LocalVariable A.m(int, String...).l | final",
                "LocalVariable A.m(int, String...).k | final",
                "LocalVariable A.m(int, String...).v |"), declared(model));
        // a parameter: from its type to its name; a local variable: from its type to the end of its initializer
        assertEquals(sorted(
                anchor(source, "Parameter A.m(int, String...).p", "int p"),
                anchor(source, "Parameter A.m(int, String...).q", "String... q"),
                anchor(source, "LocalVariable A.m(int, String...).l", "int l = 1"),
                anchor(source, "LocalVariable A.m(int, String...).k", "int l = 1, k = 2"),
                anchor(source, "LocalVariable A.m(int, String...).v", "var v = l")),
                anchors(model, "Parameter", "LocalVariable"));
    }

    @Test
    void catchParametersLambdaParametersAndLoopVariablesAreLocalVariablesOfTheMethod() throws IOException {
        String source = """
                package p;
                import java.util.List;
                import java.util.function.BiFunction;
                import java.util.function.Function;
                class A {
                    void m(List<String> list) {
                        try { } catch (IllegalStateException | IllegalArgumentException e) { }
                        Function<Integer, Integer> f = x -> x;
                        BiFunction<Integer, Integer, Integer> g = (Integer a, Integer b) -> a;
                        for (String s : list) { }
                    }
                }
                """;
        FamixModel model = parse(source);
        String m = "A.m(List<String>)";
        assertEquals(sorted(
                "Method " + m + " | name=m package",
                "Parameter " + m + ".list |",
                "LocalVariable " + m + ".e |", // implicitly final (JLS 14.20), but no final written
                "LocalVariable " + m + ".f |",
                "LocalVariable " + m + ".x |",
                "LocalVariable " + m + ".g |",
                "LocalVariable " + m + ".a |",
                "LocalVariable " + m + ".b |",
                "LocalVariable " + m + ".s |"), declared(model));
        assertEquals(sorted(
                anchor(source, "Parameter " + m + ".list", "List<String> list"),
                anchor(source, "LocalVariable " + m + ".e", "IllegalStateException | IllegalArgumentException e"),
                anchor(source, "LocalVariable " + m + ".f", "Function<Integer, Integer> f = x -> x"),
                anchorPrefix(source, "LocalVariable " + m + ".x", "x -> x", 1),
                anchor(source, "LocalVariable " + m + ".g",
                        "BiFunction<Integer, Integer, Integer> g = (Integer a, Integer b) -> a"),
                anchor(source, "LocalVariable " + m + ".a", "Integer a"),
                anchor(source, "LocalVariable " + m + ".b", "Integer b"),
                anchor(source, "LocalVariable " + m + ".s", "String s")),
                anchors(model, "Parameter", "LocalVariable"));
    }

    @Test
    void thisAndSuperAreCreatedWhereWrittenAndAnchoredOnTheirFirstOccurrenceButNotForConstructorCalls() throws IOException {
        String source = """
                package p;
                class B { int x; B(int i) { } }
                class A extends B {
                    int y;
                    A() { this(1); }
                    A(int i) { super(i); }
                    int f() { return this.y + this.y + super.x + super.x; }
                    int g() { return y; }
                    Object h() { return (Runnable) () -> this.toString(); }
                }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "ImplicitVariable A.f().this |",
                "ImplicitVariable A.f().super |",
                "ImplicitVariable A.h().this |"), declared(model).stream()
                .filter(row -> row.startsWith("ImplicitVariable")).toList());
        assertEquals(sorted(
                anchorPrefix(source, "ImplicitVariable A.f().this", "this.y + this.y", 4), // the first one
                anchorPrefix(source, "ImplicitVariable A.f().super", "super.x", 5),
                anchorPrefix(source, "ImplicitVariable A.h().this", "this.toString", 4)),
                anchors(model, "ImplicitVariable"));
    }

    @Test
    void stubMethodsHaveTheSignatureOfTheirBindingAndOneEntityForAllUses() throws IOException {
        FamixModel model = parse("""
                package p;
                import java.util.ArrayList;
                import java.util.List;
                class A {
                    String m(List<String> list, Object o) {
                        list.add("a");
                        list.add("b");
                        String.format("%d", 1);
                        Math.max(1, 2);
                        new ArrayList<String>();
                        return String.valueOf(1) + o.toString() + list.size();
                    }
                }
                """);
        // the signature comes from the declaration: type variables by name (add(E)), varargs as written
        assertEquals(sorted(
                "Method List.add(E) | name=add stub",
                "Method List.size() | name=size stub",
                "Method String.format(String, Object...) | name=format stub static",
                "Method Math.max(int, int) | name=max stub static",
                "Method ArrayList.ArrayList() | name=ArrayList stub",
                "Method String.valueOf(int) | name=valueOf stub static",
                "Method Object.toString() | name=toString stub"), stubs(model));
    }

    @Test
    void stubAttributesAndEnumValuesOfLibraryTypes() throws IOException {
        FamixModel model = parse("""
                package p;
                import java.util.concurrent.TimeUnit;
                class A {
                    Object m() {
                        System.out.println(Integer.MAX_VALUE);
                        return TimeUnit.SECONDS;
                    }
                    int n(int[] a) { return a.length; }
                }
                """);
        assertEquals(sorted(
                "Attribute System.out | stub static",
                "Attribute Integer.MAX_VALUE | stub static",
                "EnumValue TimeUnit.SECONDS | stub",
                "Method PrintStream.println(int) | name=println stub"), stubs(model));
    }

    @Test
    void qualifiedThisAndSuperCountAsKeywords() throws IOException {
        String source = """
                package p;
                interface I { default void d() { } }
                class A implements I {
                    class In {
                        Object f() { return A.this; }
                    }
                    public void d() { I.super.d(); }
                }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "ImplicitVariable In.f().this |",
                "ImplicitVariable A.d().super |"), declared(model).stream()
                .filter(row -> row.startsWith("ImplicitVariable")).toList());
        assertEquals(sorted(
                anchorPrefix(source, "ImplicitVariable In.f().this", "A.this", 6).replace(
                        String.valueOf(source.indexOf("A.this") + 1), String.valueOf(source.indexOf("A.this") + 3)),
                anchorPrefix(source, "ImplicitVariable A.d().super", "super.d", 5)),
                anchors(model, "ImplicitVariable"));
    }

    @Test
    void membersOfUnresolvedTypesGetStubsFromTheUse() throws IOException {
        FamixModel model = parse("""
                package p;
                import lib.Imp;
                class A {
                    Imp f;
                    void m(Imp x, lib.Q z, int n, Object o) {
                        x.go(1);
                        x.go(2);
                        x.go("s", n, o, null, unknown());
                        z.go();
                        Imp.stat(2);
                        lib.Q.stat();
                        new Imp(4);
                        new lib.Q();
                        f.field = 1;
                        int i = x.field + Imp.CONST;
                    }
                }
                """);
        // one stub per (type, signature) / (type, name); class side through the type name
        assertEquals(sorted(
                "Method Imp.go(int) | name=go stub",
                "Method Imp.go(String, int, Object, null, ?) | name=go stub",
                "Method Q.go() | name=go stub",
                "Method Imp.stat(int) | name=stat stub static",
                "Method Q.stat() | name=stat stub static",
                "Method Imp.Imp(int) | name=Imp stub",
                "Method Q.Q() | name=Q stub",
                "Attribute Imp.field | stub",
                "Attribute Imp.CONST | stub static"), stubs(model));
    }

    @Test
    void anUnresolvedMemberUsedBothWaysIsClassSideIfOneUseIsThroughTheTypeName() throws IOException {
        FamixModel model = parse("""
                package p;
                import lib.Imp;
                class A { void m(Imp x) { x.go(); Imp.go(); } }
                """);
        assertEquals(List.of("Method Imp.go() | name=go stub static"), stubs(model));
    }

    @Test
    void sameNamedVariablesInSiblingScopesAreDistinctEntities() throws IOException {
        FamixModel model = parse("""
                package p;
                import java.util.function.Function;
                class A {
                    void m() {
                        for (int i = 0; i < 1; i++) { }
                        for (int i = 0; i < 1; i++) { }
                        Function<Integer, Integer> f = x -> x;
                        Function<Integer, Integer> g = x -> x;
                    }
                }
                """);
        assertEquals(2, declared(model).stream().filter(row -> row.equals("LocalVariable A.m().i |")).count());
        assertEquals(2, declared(model).stream().filter(row -> row.equals("LocalVariable A.m().x |")).count());
    }

    @Test
    void localAndAnonymousClassesAreContainedInTheEnclosingMethodOrInitializer() throws IOException {
        FamixModel model = parse("""
                package p;
                class A {
                    Object field = new Object() { };
                    static Runnable sfield = new Runnable() { public void run() { } };
                    static { class InBlock { } }
                    void m() {
                        class Local { Object inner = new Object() { }; }
                        Object o = new Object() { };
                    }
                }
                """);
        List<String> types = TypeRows.typeRows(model).stream().filter(row -> !row.contains(" stub")).toList();
        assertTrue(types.contains("Class Local package | typeContainer=Method:m()"), types.toString());
        assertTrue(types.contains("Class InBlock package | typeContainer=Method:<Initializer>()"), types.toString());
        assertEquals(3, types.stream().filter(row -> row.equals("Class _Anonymous(Object) | typeContainer=Method:<Initializer>()")
                || row.equals("Class _Anonymous(Object) | typeContainer=Method:m()")).count(), types.toString());
        // the anonymous class of Local's field initializer is in Local's own <Initializer>, not in m()
        var model2 = MemberRows.rows(model);
        assertTrue(model2.contains("Initializer Local.<Initializer>() | name=<Initializer>"), model2.toString());
        assertTrue(model2.contains("Initializer A.<Initializer>() | name=<Initializer>"), model2.toString());
        assertTrue(model2.contains("Initializer A.<Initializer>() | name=<Initializer> static"), model2.toString());
    }

    @Test
    void enumValuesAndTheirAttributes() throws IOException {
        String source = """
                package p;
                enum E {
                    A, B(1) { void f() { } }, C(2);
                    int weight;
                    E() { }
                    E(int w) { }
                }
                enum F { X, Y }
                enum G { P(1), Q(2) }
                enum H { L(x -> x); H(java.util.function.Function<Integer, Integer> f) { } }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "EnumValue E.A |",
                "EnumValue E.B |",
                "Attribute E.weight | package",
                "Method E.E() | name=E private", // JDT: the constructor of an enum is implicitly private (JLS 8.9.2)
                "Method E.E(int) | name=E private",
                "Parameter E.E(int).w |",
                "Method _Anonymous(E).f() | name=f package",
                "Initializer E.<Initializer>() | name=<Initializer> static", // the body of B needs an owner
                "EnumValue E.C |", // plain constants (C(2), G.P) create no <Initializer>
                "EnumValue F.X |",
                "EnumValue F.Y |",
                "EnumValue G.P |",
                "EnumValue G.Q |",
                "EnumValue H.L |",
                "Method H.H(Function<Integer, Integer>) | name=H private",
                "Parameter H.H(Function<Integer, Integer>).f |",
                // the lambda of L(...) needs an owner: the static <Initializer> of H, created for it only
                "Initializer H.<Initializer>() | name=<Initializer> static",
                "LocalVariable H.<Initializer>().x |"), declared(model));
        // an enum value is anchored on the whole constant (a choice made here: the docs do not cover it)
        assertEquals(sorted(
                anchorPrefix(source, "EnumValue E.A", "A,", 1),
                anchor(source, "EnumValue E.B", "B(1) { void f() { } }"),
                anchorPrefix(source, "EnumValue F.X", "X, Y", 1),
                anchorPrefix(source, "EnumValue F.Y", "Y }", 1),
                anchor(source, "EnumValue E.C", "C(2)"),
                anchor(source, "EnumValue G.P", "P(1)"),
                anchor(source, "EnumValue G.Q", "Q(2)"),
                anchor(source, "EnumValue H.L", "L(x -> x)")), anchors(model, "EnumValue"));
    }

    @Test
    void annotationTypeAttributesAndConstants() throws IOException {
        String source = """
                package p;
                @interface N {
                    String[] names() default {};
                    int MAX = 3;
                }
                """;
        FamixModel model = parse(source);
        assertEquals(sorted(
                "AnnotationTypeAttribute N.names |",
                "Attribute N.MAX | public final static",
                "Initializer N.<Initializer>() | name=<Initializer> static"), declared(model));
        assertEquals(sorted(
                anchor(source, "AnnotationTypeAttribute N.names", "String[] names() default {};"),
                anchor(source, "Attribute N.MAX", "int MAX = 3;")), anchors(model, "AnnotationTypeAttribute", "Attribute"));
    }

    @Test
    void anchorsStartAtTheFirstAnnotationOrModifierAndSkipTheJavadoc() throws IOException {
        String source = """
                package p;
                class A {
                    /** doc */
                    @Deprecated
                    public int f;

                    /** doc */
                    @SuppressWarnings("x") final
                    void m() { }

                    /** doc */
                    abstract void n();
                }
                """.replace("abstract void n();", "native void n();");
        FamixModel model = parse(source);
        assertEquals(sorted(
                anchor(source, "Attribute A.f", "@Deprecated\n    public int f;"),
                anchor(source, "Method A.m()", "@SuppressWarnings(\"x\") final\n    void m() { }"),
                anchor(source, "Method A.n()", "native void n();")), anchors(model, "Attribute", "Method"));
    }

    @Test
    void aLambdaOfAnUnresolvedInterfaceStillHasItsParameterAsLocalVariable() throws IOException {
        FamixModel model = parse("package p;\nclass A { void m() { lib.Fn f = x -> x; } }\n");
        assertEquals(sorted(
                "Method A.m() | name=m package",
                "LocalVariable A.m().f |",
                "LocalVariable A.m().x |"), declared(model));
    }

    @Test
    void aMethodWithoutReturnTypeAndNotNamedLikeItsClassIsBuiltFromItsDeclaration() throws IOException {
        FamixModel model = parse("""
                package p;
                class A {
                    private broken(int a) { class L { } int x = 1; }
                    void ok() { }
                }
                """);
        assertEquals(sorted("LocalVariable A.broken(int).x |", "Method A.broken(int) | name=broken private",
                "Method A.ok() | name=ok package", "Parameter A.broken(int).a |"), declared(model));
        assertTrue(TypeRows.typeRows(model).contains("Class L package | typeContainer=Method:broken(int)"),
                TypeRows.typeRows(model).toString());
    }
}
