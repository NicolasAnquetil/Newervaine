package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the rules of the behavioural associations (Access, Invocation, Reference) the five worked examples do not
 * cover, each on a small program: compound assignment and {@code ++}, {@code this.x}, field initializers, lambdas,
 * static calls (receiver and Reference), chained calls, overloads, {@code super.m()}, {@code this(...)} and
 * {@code super(...)}, anonymous classes of a class and of an interface, class literals, static fields through a
 * type, members of unresolved types, method references, and what has no entity.
 * Collaborators: {@link AssociationRows}, {@link TypeRows}.
 */
class BehaviourRulesTest {

    private static final List<String> KINDS = List.of("Access", "Invocation", "Reference");

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    private static List<String> rows(FamixModel model, String... kinds) {
        return only(AssociationRows.rows(model), kinds);
    }

    private static List<String> anchors(FamixModel model, String... kinds) {
        return only(AssociationRows.anchorRows(model), kinds);
    }

    private static List<String> only(List<String> rows, String... kinds) {
        List<String> kept = new ArrayList<>(rows);
        kept.removeIf(row -> List.of(kinds).stream().noneMatch(kind -> row.startsWith(kind + " ")));
        return kept;
    }

    private static List<String> sorted(String... rows) {
        List<String> sorted = new ArrayList<>(List.of(rows));
        sorted.sort(null);
        return sorted;
    }

    /** The anchor row of an association: its row, then {@code file start-end UTF-8}. */
    private static String anchored(String row, String source, String marker, String text) {
        int start = source.indexOf(text, source.indexOf(marker));
        assertTrue(start >= 0, text);
        return row + " p/A.java " + (start + 1) + "-" + (start + text.length()) + " UTF-8";
    }

    @Test
    void aCompoundAssignmentAndAnIncrementAreOneWriteAccess() throws IOException {
        String source = """
                package p;
                class A {
                    int x;
                    void m() {
                        x += 1;
                        x++;
                        --x;
                    }
                }
                """;
        var model = parse(source);
        String write = "Access A.m() -> Attribute A.x write";
        assertEquals(sorted(write, write, write), rows(model, "Access"));
        assertEquals(sorted(
                anchored(write, source, "x += 1", "x"),
                anchored(write, source, "x++", "x"),
                anchored(write, source, "--x", "x")), anchors(model, "Access"));
    }

    @Test
    void thisDotXGivesAnAccessToThisAndOneToX() throws IOException {
        String source = """
                package p;
                class A {
                    int x;
                    void m() {
                        this.x = 1;
                        int y = this.x;
                    }
                }
                """;
        var model = parse(source);
        String self = "Access A.m() -> ImplicitVariable A.m().this";
        assertEquals(sorted(
                self, self,
                "Access A.m() -> Attribute A.x write",
                "Access A.m() -> Attribute A.x",
                "Access A.m() -> LocalVariable A.m().y write"), rows(model, "Access"));
        assertEquals(sorted(
                anchored(self, source, "this.x = 1", "this"),
                anchored(self, source, "int y", "this"),
                anchored("Access A.m() -> Attribute A.x write", source, "this.x = 1", "x"),
                anchored("Access A.m() -> Attribute A.x", source, "int y", "x"),
                anchored("Access A.m() -> LocalVariable A.m().y write", source, "int y", "y")), anchors(model, "Access"));
    }

    @Test
    void aFieldInitializerIsWrittenByTheInitializerOfItsType() throws IOException {
        String source = """
                package p;
                class A {
                    int a = 1;
                    static int b = 2;
                    int c;
                    Object o = new A();
                    int d = a + 1;
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.<Initializer>() -> Attribute A.a write",
                "Access A.<Initializer>() -> Attribute A.b write",
                "Access A.<Initializer>() -> Attribute A.o write",
                "Access A.<Initializer>() -> Attribute A.d write",
                "Access A.<Initializer>() -> Attribute A.a",
                "Reference A.<Initializer>() -> A"), rows(model, "Access", "Reference"));
        assertEquals(sorted(
                anchored("Access A.<Initializer>() -> Attribute A.a write", source, "int a", "a"),
                anchored("Access A.<Initializer>() -> Attribute A.b write", source, "int b", "b"),
                anchored("Access A.<Initializer>() -> Attribute A.o write", source, "Object o", "o"),
                anchored("Access A.<Initializer>() -> Attribute A.d write", source, "int d", "d"),
                anchored("Access A.<Initializer>() -> Attribute A.a", source, "a + 1", "a"),
                anchored("Reference A.<Initializer>() -> A", source, "new A()", "A")), anchors(model, "Access", "Reference"));
    }

    @Test
    void aLambdaBodyBelongsToTheEnclosingMethod() throws IOException {
        String source = """
                package p;
                class A {
                    int x;
                    void m() {
                        java.util.function.IntUnaryOperator f = v -> v + x;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.m() -> LocalVariable A.m().f write",
                "Access A.m() -> LocalVariable A.m().v",
                "Access A.m() -> Attribute A.x"), rows(model, "Access"));
    }

    @Test
    void aStaticCallHasTheTypeAsReceiverAndReferencesIt() throws IOException {
        String source = """
                package p;
                class B {
                    static void s() { }
                }
                class A {
                    void m() {
                        B.s();
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Invocation A.m() receiver B s() -> Method B.s()",
                "Reference A.m() -> B"), rows(model, "Invocation", "Reference"));
        assertEquals(sorted(
                anchored("Invocation A.m() receiver B s() -> Method B.s()", source, "B.s()", "B.s()"),
                anchored("Reference A.m() -> B", source, "B.s()", "B")), anchors(model, "Invocation", "Reference"));
    }

    @Test
    void aChainedCallHasNoReceiverWhenItsReceiverIsACallResult() throws IOException {
        String source = """
                package p;
                class B {
                    B self() { return this; }
                }
                class A {
                    void m(B b) {
                        b.self().self();
                    }
                }
                """;
        var model = parse(source);
        String first = "Invocation A.m(B) receiver Parameter A.m(B).b self() -> Method B.self()";
        String second = "Invocation A.m(B) self() -> Method B.self()";
        assertEquals(sorted(first, second), rows(model, "Invocation"));
        assertEquals(sorted(
                anchored(first, source, "b.self()", "b.self()"),
                anchored(second, source, "b.self()", "b.self().self()")), anchors(model, "Invocation"));
    }

    @Test
    void overloadsAreToldApartByTheResolvedMethod() throws IOException {
        String source = """
                package p;
                class A {
                    void f(int i) { }
                    void f(String s) { }
                    void m() {
                        f(1);
                        f("a");
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Invocation A.m() f(int) -> Method A.f(int)",
                "Invocation A.m() f(String) -> Method A.f(String)"), rows(model, "Invocation"));
    }

    @Test
    void superDotMFindsTheMethodFromTheSuperclass() throws IOException {
        String source = """
                package p;
                class G {
                    void m() { }
                }
                class P extends G { }
                class A extends P {
                    void m() {
                        super.m();
                    }
                }
                """;
        var model = parse(source);
        String invocation = "Invocation A.m() receiver ImplicitVariable A.m().super m() -> Method G.m()";
        assertEquals(sorted(invocation), rows(model, "Invocation"));
        assertEquals(sorted(anchored(invocation, source, "super.m()", "super.m()")), anchors(model, "Invocation"));
    }

    @Test
    void writtenConstructorCallsAreInvocationsWithoutReceiverNorImplicitVariable() throws IOException {
        String source = """
                package p;
                class C { }
                class D extends C {
                    D() { }
                }
                class P {
                    P(int i) { }
                }
                class A extends P {
                    A() {
                        this(1);
                    }
                    A(int i) {
                        super(i);
                    }
                }
                """;
        var model = parse(source);
        String self = "Invocation A.A() A(int) -> Method A.A(int)";
        String parent = "Invocation A.A(int) P(int) -> Method P.P(int)";
        // the implicit super() of D() and of the classes without constructor is not an Invocation (G17)
        assertEquals(sorted(self, parent, "Access A.A(int) -> Parameter A.A(int).i"),
                rows(model, "Invocation", "Access"));
        assertEquals(sorted(anchored(self, source, "this(1)", "this(1)"), anchored(parent, source, "super(i)", "super(i)"),
                anchored("Access A.A(int) -> Parameter A.A(int).i", source, "super(i)", "i")),
                anchors(model, "Invocation", "Access"));
    }

    @Test
    void anAnonymousClassOfAClassInvokesItsConstructorAnOneOfAnInterfaceDoesNot() throws IOException {
        String source = """
                package p;
                class P {
                    P(int i) { }
                }
                interface I { }
                class A {
                    void m() {
                        new P(1) { };
                        new I() { };
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Invocation A.m() P(int) -> Method P.P(int)"), rows(model, "Invocation"));
        assertEquals(sorted(anchored("Invocation A.m() P(int) -> Method P.P(int)", source, "new P(1)", "P")),
                anchors(model, "Invocation"));
        assertEquals(sorted("Reference A.m() -> P", "Reference A.m() -> I"), rows(model, "Reference"));
        assertEquals(sorted(anchored("Reference A.m() -> P", source, "new P(1)", "P"),
                anchored("Reference A.m() -> I", source, "new I()", "I")), anchors(model, "Reference"));
    }

    @Test
    void anAnonymousClassMethodIsItsOwnAccessor() throws IOException {
        String source = """
                package p;
                class A {
                    int x;
                    void m() {
                        new Runnable() {
                            public void run() { x++; }
                        };
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Access _Anonymous(Runnable).run() -> Attribute A.x write"), rows(model, "Access"));
    }

    @Test
    void aClassLiteralIsAReferenceToTheType() throws IOException {
        String source = """
                package p;
                class A {
                    void m() {
                        Object c = A.class;
                        Object d = int.class;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Reference A.m() -> A", "Reference A.m() -> int"), rows(model, "Reference"));
        assertEquals(sorted(anchored("Reference A.m() -> A", source, "A.class", "A"),
                anchored("Reference A.m() -> int", source, "int.class", "int")), anchors(model, "Reference"));
    }

    @Test
    void aStaticFieldThroughATypeIsAnAccessAndAReferenceToTheType() throws IOException {
        String source = """
                package p;
                class B {
                    static int k;
                }
                class A {
                    void m() {
                        int v = B.k;
                        B.k = 3;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.m() -> LocalVariable A.m().v write",
                "Access A.m() -> Attribute B.k",
                "Access A.m() -> Attribute B.k write",
                "Reference A.m() -> B", "Reference A.m() -> B"), rows(model, "Access", "Reference"));
        assertEquals(sorted(
                anchored("Access A.m() -> LocalVariable A.m().v write", source, "int v", "v"),
                anchored("Access A.m() -> Attribute B.k", source, "int v", "k"),
                anchored("Access A.m() -> Attribute B.k write", source, "B.k = 3", "k"),
                anchored("Reference A.m() -> B", source, "int v", "B"),
                anchored("Reference A.m() -> B", source, "B.k = 3", "B")), anchors(model, "Access", "Reference"));
    }

    @Test
    void aLibraryFieldIsAnAccessToItsStubAndTheCallOnItHasItAsReceiver() throws IOException {
        String source = """
                package p;
                class A {
                    void m() {
                        System.out.println(1);
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.m() -> Attribute System.out",
                "Invocation A.m() receiver Attribute System.out println(int) -> Method PrintStream.println(int)",
                "Reference A.m() -> System"), rows(model, KINDS.toArray(String[]::new)));
    }

    @Test
    void membersOfAnUnresolvedTypeAreInvokedOnTheirStubs() throws IOException {
        String source = """
                package p;
                import lib.Unk;
                class A {
                    Unk w;
                    void m(Unk x) {
                        x.go(1);
                        Bar.stat();
                        new Unk(2);
                        int q = w.f;
                        foo.bar();
                        undefined();
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Invocation A.m(Unk) receiver Parameter A.m(Unk).x go(int) -> Method Unk.go(int)",
                "Invocation A.m(Unk) receiver Bar stat() -> Method Bar.stat()",
                "Invocation A.m(Unk) Unk(int) -> Method Unk.Unk(int)",
                "Access A.m(Unk) -> Parameter A.m(Unk).x",
                "Access A.m(Unk) -> Attribute A.w",
                "Access A.m(Unk) -> Attribute Unk.f",
                "Access A.m(Unk) -> LocalVariable A.m(Unk).q write",
                "Reference A.m(Unk) -> Bar",
                "Reference A.m(Unk) -> Unk"), rows(model, KINDS.toArray(String[]::new)));
        assertEquals(sorted(
                anchored("Invocation A.m(Unk) receiver Parameter A.m(Unk).x go(int) -> Method Unk.go(int)", source, "x.go(1)", "x.go(1)"),
                anchored("Invocation A.m(Unk) receiver Bar stat() -> Method Bar.stat()", source, "Bar.stat()", "Bar.stat()"),
                anchored("Invocation A.m(Unk) Unk(int) -> Method Unk.Unk(int)", source, "new Unk(2)", "Unk"),
                anchored("Access A.m(Unk) -> Parameter A.m(Unk).x", source, "x.go(1)", "x"),
                anchored("Access A.m(Unk) -> Attribute A.w", source, "w.f", "w"),
                anchored("Access A.m(Unk) -> Attribute Unk.f", source, "w.f", "f"),
                anchored("Access A.m(Unk) -> LocalVariable A.m(Unk).q write", source, "int q", "q"),
                anchored("Reference A.m(Unk) -> Bar", source, "Bar.stat()", "Bar"),
                anchored("Reference A.m(Unk) -> Unk", source, "new Unk(2)", "Unk")), anchors(model, KINDS.toArray(String[]::new)));
    }

    @Test
    void anAnonymousClassOfAnUnresolvedTypeInvokesTheStubConstructorLikeAPlainCreation() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {
                        new Unk(2) { };
                    }
                }
                """);
        assertEquals(sorted("Invocation A.m() Unk(int) -> Method Unk.Unk(int)"), rows(model, "Invocation"));
    }

    @Test
    void aDiamondCreationInTheArgumentOfAnUnresolvedCallInvokesTheLibraryConstructor() throws IOException {
        // JDT cannot infer the diamond there and gives a synthetic generic method `<factory>`, not the constructor
        var model = parse("""
                package p;
                import java.util.HashSet;
                class A {
                    void m() {
                        unknown(new HashSet<>());
                    }
                }
                """);
        assertEquals(sorted("Invocation A.m() HashSet() -> Method HashSet.HashSet()"), rows(model, "Invocation"));
    }

    @Test
    void anAnonymousClassArgumentOfAnUnresolvedCallIsNamedByItsWrittenSupertype() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {
                        new Unk(new Other() { }, null, 1) { };
                    }
                }
                """);
        assertEquals(sorted("Invocation A.m() Other() -> Method Other.Other()",
                "Invocation A.m() Unk(Other, null, int) -> Method Unk.Unk(Other, null, int)"), rows(model, "Invocation"));
    }

    @Test
    void aMethodReferenceGivesNoInvocationNorReference() throws IOException {
        // Reference.md: a Method cannot be the referredEntity of a Reference; X::m is not an invocation
        String source = """
                package p;
                class A {
                    void m() {
                        Runnable r = this::m;
                        java.util.function.Function<String, Integer> f = String::length;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(List.of(), rows(model, "Invocation", "Reference"));
        assertEquals(sorted(
                "Access A.m() -> ImplicitVariable A.m().this",
                "Access A.m() -> LocalVariable A.m().r write",
                "Access A.m() -> LocalVariable A.m().f write"), rows(model, "Access"));
    }

    @Test
    void whatHasNoEntityGivesNoAssociation() throws IOException {
        // no default constructor (G17), no length entity for an array, values() of an enum is not declared
        String source = """
                package p;
                enum E { ONE }
                class A {
                    void m(int[] array) {
                        A a = new A();
                        int n = array.length;
                        E[] all = E.values();
                        E one = E.ONE;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.m(int[]) -> Parameter A.m(int[]).array",
                "Access A.m(int[]) -> LocalVariable A.m(int[]).a write",
                "Access A.m(int[]) -> LocalVariable A.m(int[]).n write",
                "Access A.m(int[]) -> LocalVariable A.m(int[]).all write",
                "Access A.m(int[]) -> LocalVariable A.m(int[]).one write",
                "Access A.m(int[]) -> EnumValue E.ONE",
                "Reference A.m(int[]) -> A", "Reference A.m(int[]) -> E", "Reference A.m(int[]) -> E"),
                rows(model, "Access", "Invocation", "Reference"));
    }

    @Test
    // The annotation values are text (their constants give no Access) until the metamodel allows it (Famix#1163).
    void annotationConstantsAreTextWithNoAccessUntilFamix1163() throws IOException {
        String source = """
                package p;
                @SuppressWarnings(A.K)
                class A {
                    static final String K = "k";
                    @SuppressWarnings(K)
                    void m() { }
                }
                @interface Q {
                    String v() default A.K;
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Access A.<Initializer>() -> Attribute A.K write"), rows(model, KINDS.toArray(String[]::new)));
        assertEquals(List.of("@SuppressWarnings(stub) on Class A | value(stub)=A.K",
                "@SuppressWarnings(stub) on Method A.m() | value(stub)=K"), AnnotationRows.attributes(model));
    }

    @Test
    void superDotXIsOneAccessToSuperAndOneToTheField() throws IOException {
        String source = """
                package p;
                class P {
                    int x;
                }
                class A extends P {
                    void m() {
                        super.x = 1;
                        int y = super.x;
                    }
                }
                """;
        var model = parse(source);
        String self = "Access A.m() -> ImplicitVariable A.m().super";
        assertEquals(sorted(self, self,
                "Access A.m() -> Attribute P.x write",
                "Access A.m() -> Attribute P.x",
                "Access A.m() -> LocalVariable A.m().y write"), rows(model, "Access"));
        assertEquals(sorted(
                anchored(self, source, "super.x = 1", "super"),
                anchored(self, source, "int y", "super"),
                anchored("Access A.m() -> Attribute P.x write", source, "super.x = 1", "x"),
                anchored("Access A.m() -> Attribute P.x", source, "int y", "x"),
                anchored("Access A.m() -> LocalVariable A.m().y write", source, "int y", "y")), anchors(model, "Access"));
    }

    @Test
    void anEnhancedForVariableIsWrittenByTheLoop() throws IOException {
        String source = """
                package p;
                class A {
                    void m(int[] array) {
                        for (int v : array) { }
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access A.m(int[]) -> LocalVariable A.m(int[]).v write",
                "Access A.m(int[]) -> Parameter A.m(int[]).array"), rows(model, "Access"));
        assertEquals(sorted(
                anchored("Access A.m(int[]) -> LocalVariable A.m(int[]).v write", source, "for (int v", "v"),
                anchored("Access A.m(int[]) -> Parameter A.m(int[]).array", source, ": array", "array")), anchors(model, "Access"));
    }

    @Test
    void outerThisIsTheThisOfTheCurrentMethod() throws IOException {
        String source = """
                package p;
                class A {
                    void f() { }
                    class I {
                        void m() {
                            A.this.f();
                        }
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Access I.m() -> ImplicitVariable I.m().this",
                "Invocation I.m() receiver ImplicitVariable I.m().this f() -> Method A.f()"), rows(model, "Access", "Invocation"));
    }
}
