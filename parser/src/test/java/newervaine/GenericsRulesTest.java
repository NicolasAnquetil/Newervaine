package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.Type;
import org.moosetechnology.model.famix.famixjavaentities.TypeParameter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: the generics rules the worked example 3 does not cover, each on a small program: the TypeParameters of
 * generic classes, interfaces, methods and constructors (declared and stub), their upper bounds and anchors, the
 * Parametric* associations and their Concretizations for each kind of type argument and each kind of use.
 * Collaborators: {@link TypeRows}, {@link AssociationRows}.
 */
class GenericsRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    private static List<String> sorted(String... rows) {
        List<String> sorted = new ArrayList<>(List.of(rows));
        Collections.sort(sorted);
        return sorted;
    }

    /** {@code T of ParametricClass C [stub] upperBound=Number}, one row per TypeParameter, sorted. */
    private static List<String> typeParameters(FamixModel model) {
        List<String> rows = new ArrayList<>();
        for (TypeParameter each : model.repository().all(TypeParameter.class)) {
            assertSame(each.getGenericEntity(), each.getTypeContainer(), "typeContainer is the generic entity");
            rows.add(each.getName() + " of " + each.getGenericEntity().getClass().getSimpleName() + " "
                    + nameOf(each.getGenericEntity()) + (Boolean.TRUE.equals(each.getIsStub()) ? " stub" : "")
                    + " upperBound=" + nameOf(each.getUpperBound()));
        }
        Collections.sort(rows);
        return rows;
    }

    private static String nameOf(Object entity) {
        return entity instanceof Method method ? method.getSignature() : ((Type) entity).getName();
    }

    private static List<String> declaredParameters(FamixModel model) {
        List<String> rows = typeParameters(model);
        rows.removeIf(row -> row.contains(" stub "));
        return rows;
    }

    @Test
    void anUnboundedTypeParameterHasObjectAsUpperBound() throws IOException {
        var model = parse("package p;\nclass A<T> { }\ninterface I<S, U> { }\n");
        assertEquals(sorted("T of ParametricClass A upperBound=Object", "S of ParametricInterface I upperBound=Object",
                "U of ParametricInterface I upperBound=Object"), declaredParameters(model));
    }

    @Test
    void aBoundedTypeParameterHasItsBoundAndSeveralBoundsGiveTheFirst() throws IOException {
        var model = parse("""
                package p;
                import java.io.Serializable;
                class A<N extends Number, M extends Number & Comparable<M> & Serializable, C extends Comparable<C>> { }
                """);
        assertEquals(sorted("N of ParametricClass A upperBound=Number", "M of ParametricClass A upperBound=Number",
                "C of ParametricClass A upperBound=Comparable"), declaredParameters(model));
    }

    @Test
    void aBoundCanBeAnotherTypeParameterOrTheClassItself() throws IOException {
        var model = parse("""
                package p;
                class A<T extends A<T, U, V>, U extends V, V> {
                    <X extends T> void m(X x) { }
                }
                """);
        assertEquals(sorted("T of ParametricClass A upperBound=A", "U of ParametricClass A upperBound=V",
                "V of ParametricClass A upperBound=Object", "X of ParametricMethod m(X) upperBound=T"),
                declaredParameters(model));
    }

    @Test
    void methodsAndConstructorsHaveTheirOwnTypeParameters() throws IOException {
        var model = parse("""
                package p;
                class A<T> {
                    <R> R id(R r) { return r; }
                    <S extends Number> A(S seed) { }
                }
                """);
        assertEquals(sorted("T of ParametricClass A upperBound=Object", "R of ParametricMethod id(R) upperBound=Object",
                "S of ParametricMethod A(S) upperBound=Number"), declaredParameters(model));
    }

    @Test
    void theTypeParametersOfALibraryTypeAreStubs() throws IOException {
        var model = parse("package p;\nclass A { java.util.Map<String, String> m; }\n");
        List<String> stubs = typeParameters(model);
        assertEquals(sorted("K of ParametricInterface Map stub upperBound=Object",
                "V of ParametricInterface Map stub upperBound=Object"), stubs);
    }

    @Test
    void aTypeParameterIsAnchoredFromItsNameToTheEndOfItsBounds() throws IOException {
        String source = "package p;\nclass A<T extends Number & Comparable<T>, U> { }\n";
        var model = parse(source);
        List<String> anchors = new ArrayList<>();
        for (TypeParameter each : model.repository().all(TypeParameter.class)) {
            if (each.getSourceAnchor() != null) {
                IndexedFileAnchor anchor = (IndexedFileAnchor) each.getSourceAnchor();
                anchors.add(each.getName() + " " + anchor.getStartPos() + "-" + anchor.getEndPos());
            }
        }
        Collections.sort(anchors);
        String first = "T extends Number & Comparable<T>";
        int start = source.indexOf(first);
        int u = source.indexOf("U");
        assertEquals(sorted("T " + (start + 1) + "-" + (start + first.length()), "U " + (u + 1) + "-" + (u + 1)), anchors);
    }

    @Test
    void anUnresolvedBoundIsTheStubOfTheMissingType() throws IOException {
        var model = parse("package p;\nclass A<T extends lib.Missing> { }\n");
        assertEquals(sorted("T of ParametricClass A upperBound=Missing"), declaredParameters(model));
    }

    @Test
    void oneTypeParameterEntityPerDeclarationWhateverTheUses() throws IOException {
        var model = parse("""
                package p;
                class A<T> {
                    T a; T b;
                    T get(T t) { return t; }
                }
                """);
        assertEquals(1, model.repository().all(TypeParameter.class).stream().filter(each -> each.getName().equals("T")).count());
    }

    // ---- Parametric associations and Concretizations ----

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

    /** The Concretizations (rows, or anchored rows) triggered by an association of this kind. */
    private static List<String> triggeredBy(List<String> rows, String kind) {
        List<String> kept = new ArrayList<>(rows);
        kept.removeIf(row -> !row.startsWith("Concretization [" + kind + " "));
        return kept;
    }

    /** The anchor {@code start-end} (bytes from 1, end inclusive) of the first {@code text} after {@code marker}. */
    private static String at(String source, String marker, String text) {
        int start = source.indexOf(text, source.indexOf(marker));
        assertTrue(start >= 0, text);
        return (start + 1) + "-" + (start + text.length());
    }

    @Test
    void aParameterizedTypeIsTheParametricEntityTypingWithOneConcretizationPerTypeParameter() throws IOException {
        String source = "package p;\nclass A<T> {\n    java.util.Map<String, T> m;\n}\n";
        var model = parse(source);
        assertEquals(sorted("EntityTyping Attribute A.m -> Map parametric"), rows(model, "EntityTyping"));
        assertEquals(sorted("Concretization [EntityTyping Attribute A.m -> Map parametric] K of Map by String",
                "Concretization [EntityTyping Attribute A.m -> Map parametric] V of Map by T"),
                rows(model, "Concretization"));
        assertEquals(sorted(
                "Concretization [EntityTyping Attribute A.m -> Map parametric] K of Map by String p/A.java "
                        + at(source, "Map<", "String") + " UTF-8",
                "Concretization [EntityTyping Attribute A.m -> Map parametric] V of Map by T p/A.java "
                        + at(source, "String,", "T") + " UTF-8"), anchors(model, "Concretization"));
    }

    @Test
    void aWildcardIsConcretizedByItsBoundAndABareWildcardByObject() throws IOException {
        String source = """
                package p;
                import java.util.List;
                class A {
                    List<? extends Number> a;
                    List<? super Integer> b;
                    List<?> c;
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Concretization [EntityTyping Attribute A.a -> List parametric] E of List by Number",
                "Concretization [EntityTyping Attribute A.b -> List parametric] E of List by Integer",
                "Concretization [EntityTyping Attribute A.c -> List parametric] E of List by Object"),
                rows(model, "Concretization"));
        assertEquals(sorted(
                "Concretization [EntityTyping Attribute A.a -> List parametric] E of List by Number p/A.java "
                        + at(source, "List<", "? extends Number") + " UTF-8",
                "Concretization [EntityTyping Attribute A.b -> List parametric] E of List by Integer p/A.java "
                        + at(source, "List<", "? super Integer") + " UTF-8",
                "Concretization [EntityTyping Attribute A.c -> List parametric] E of List by Object p/A.java "
                        + at(source, "List<?>", "?") + " UTF-8"), anchors(model, "Concretization"));
    }

    @Test
    void aNestedArgumentIsTheGenericTypeAndASecondTypingOfTheSameEntityCarriesItsArguments() throws IOException {
        String source = """
                package p;
                import java.util.List;
                import java.util.Map;
                class A {
                    Map<String, List<Integer>> m;
                }
                """;
        var model = parse(source);
        assertEquals(sorted("EntityTyping Attribute A.m -> Map parametric", "EntityTyping (nested) -> List parametric"),
                rows(model, "EntityTyping"));
        assertEquals(sorted(
                "EntityTyping Attribute A.m -> Map parametric p/A.java " + at(source, "Map<", "Map<String, List<Integer>>") + " UTF-8",
                "EntityTyping (nested) -> List parametric p/A.java " + at(source, "String,", "List<Integer>") + " UTF-8"),
                anchors(model, "EntityTyping"));
        assertEquals(sorted("Concretization [EntityTyping Attribute A.m -> Map parametric] K of Map by String",
                "Concretization [EntityTyping Attribute A.m -> Map parametric] V of Map by List",
                "Concretization [EntityTyping (nested) -> List parametric] E of List by Integer"),
                rows(model, "Concretization"));
    }

    @Test
    void aRawTypeIsAPlainEntityTypingWithoutConcretization() throws IOException {
        var model = parse("package p;\nimport java.util.List;\nclass A { List raw; }\n");
        assertEquals(sorted("EntityTyping Attribute A.raw -> List"), rows(model, "EntityTyping"));
        assertEquals(List.of(), rows(model, "Concretization"));
    }

    @Test
    void aGenericMethodCalledWithWrittenOrInferredArgumentsIsAParametricInvocation() throws IOException {
        String source = """
                package p;
                import java.util.Collections;
                import java.util.List;
                class A {
                    static <T> T id(T x) { return x; }
                    void m() {
                        A.<String>id("a");
                        Integer i = id(1);
                        List<String> none = Collections.emptyList();
                        Collections.<Number>emptyList();
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Invocation A.m() receiver A id(T) -> ParametricMethod A.id(T) parametric",
                "Invocation A.m() id(T) -> ParametricMethod A.id(T) parametric",
                "Invocation A.m() receiver Collections emptyList() -> ParametricMethod Collections.emptyList() parametric",
                "Invocation A.m() receiver Collections emptyList() -> ParametricMethod Collections.emptyList() parametric"),
                rows(model, "Invocation"));
        assertEquals(sorted(
                "Concretization [Invocation A.m() receiver A id(T) -> ParametricMethod A.id(T) parametric] T of id(T) by String",
                "Concretization [Invocation A.m() id(T) -> ParametricMethod A.id(T) parametric] T of id(T) by Integer",
                "Concretization [Invocation A.m() receiver Collections emptyList() -> ParametricMethod Collections.emptyList() parametric] T of emptyList() by String",
                "Concretization [Invocation A.m() receiver Collections emptyList() -> ParametricMethod Collections.emptyList() parametric] T of emptyList() by Number"),
                triggeredBy(rows(model, "Concretization"), "Invocation"));
        // a written argument is anchored where it is written, an inferred one has no anchor
        assertEquals(sorted(
                "Concretization [Invocation A.m() receiver A id(T) -> ParametricMethod A.id(T) parametric] T of id(T) by String p/A.java "
                        + at(source, "A.<", "String") + " UTF-8",
                "Concretization [Invocation A.m() receiver Collections emptyList() -> ParametricMethod Collections.emptyList() parametric] T of emptyList() by Number p/A.java "
                        + at(source, "Collections.<", "Number") + " UTF-8"),
                triggeredBy(anchors(model, "Concretization"), "Invocation"));
    }

    @Test
    void aStaticCallOnAGenericClassIsAPlainInvocation() throws IOException {
        var model = parse("""
                package p;
                class A {
                    static class Box<T> { static Box<String> make() { return null; } }
                    void m() { Box.make(); }
                }
                """);
        assertEquals(sorted("Invocation A.m() receiver Box make() -> Method Box.make()"), rows(model, "Invocation"));
        assertEquals(List.of(), triggeredBy(rows(model, "Concretization"), "Invocation"));
    }

    @Test
    void aGenericMethodWhoseArgumentCannotBeResolvedIsAPlainInvocation() throws IOException {
        var model = parse("""
                package p;
                import java.util.List;
                class A {
                    static <T> T first(List<? extends T> xs) { return null; }
                    void m(List<? extends Number> numbers) { first(numbers); }
                }
                """);
        assertEquals(sorted("Invocation A.m(List<? extends Number>) first(List<? extends T>) -> ParametricMethod A.first(List<? extends T>)"),
                rows(model, "Invocation"));
        assertEquals(List.of(), triggeredBy(rows(model, "Concretization"), "Invocation"));
    }

    @Test
    void anUnresolvedGenericTypeIsAStubWithPositionalTypeParameters() throws IOException {
        var model = parse("""
                package p;
                class A {
                    lib.Missing<String, Integer> m;
                    lib.Other<A> o;
                    lib.Plain p;
                }
                """);
        assertEquals(sorted("T1 of ParametricClass Missing stub upperBound=Object",
                "T2 of ParametricClass Missing stub upperBound=Object",
                "T1 of ParametricClass Other stub upperBound=Object"), typeParameters(model).stream()
                .filter(row -> row.contains(" Missing ") || row.contains(" Other ")).toList());
        assertEquals(sorted("EntityTyping Attribute A.m -> Missing parametric", "EntityTyping Attribute A.o -> Other parametric",
                "EntityTyping Attribute A.p -> Plain"), rows(model, "EntityTyping"));
        assertEquals(sorted("Concretization [EntityTyping Attribute A.m -> Missing parametric] T1 of Missing by String",
                "Concretization [EntityTyping Attribute A.m -> Missing parametric] T2 of Missing by Integer",
                "Concretization [EntityTyping Attribute A.o -> Other parametric] T1 of Other by A"),
                rows(model, "Concretization"));
    }

    @Test
    void anUnresolvedGenericSuperInterfaceIsAParametricInterface() throws IOException {
        var model = parse("package p;\nclass A implements lib.Source<String> { }\n");
        assertEquals(sorted("T1 of ParametricInterface Source stub upperBound=Object"), typeParameters(model).stream()
                .filter(row -> row.contains(" Source ")).toList());
        assertEquals(sorted("Implementation A -> Source parametric"), rows(model, "Implementation"));
        assertEquals(sorted("Concretization [Implementation A -> Source parametric] T1 of Source by String"),
                rows(model, "Concretization"));
    }

    @Test
    void anArgumentThatIsItselfUnresolvedIsItsStub() throws IOException {
        var model = parse("package p;\nimport java.util.List;\nclass A { List<lib.Missing> l; }\n");
        assertEquals(sorted("Concretization [EntityTyping Attribute A.l -> List parametric] E of List by Missing"),
                rows(model, "Concretization"));
    }

    @Test
    void creatingAParameterizedTypeIsAParametricReferenceAndAnInvocationOfItsConstructor() throws IOException {
        String source = """
                package p;
                class A {
                    static class Box<T> { Box() { } }
                    void m() {
                        Box<Integer> a = new Box<Integer>();
                        Box<String> b = new Box<>();
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("Reference A.m() -> Box parametric", "Reference A.m() -> Box parametric"), rows(model, "Reference"));
        assertEquals(sorted("Invocation A.m() Box() -> Method Box.Box()", "Invocation A.m() Box() -> Method Box.Box()"),
                rows(model, "Invocation"));
        assertEquals(sorted("Concretization [Reference A.m() -> Box parametric] T of Box by Integer",
                "Concretization [Reference A.m() -> Box parametric] T of Box by String",
                "Concretization [EntityTyping LocalVariable A.m().a -> Box parametric] T of Box by Integer",
                "Concretization [EntityTyping LocalVariable A.m().b -> Box parametric] T of Box by String"),
                rows(model, "Concretization"));
        // the written argument of the first creation is anchored; the diamond of the second writes none
        assertEquals(sorted(
                "Concretization [Reference A.m() -> Box parametric] T of Box by Integer p/A.java "
                        + at(source, "new Box<", "Integer") + " UTF-8",
                "Concretization [EntityTyping LocalVariable A.m().a -> Box parametric] T of Box by Integer p/A.java "
                        + at(source, "Box<Integer> a", "Integer") + " UTF-8",
                "Concretization [EntityTyping LocalVariable A.m().b -> Box parametric] T of Box by String p/A.java "
                        + at(source, "Box<String> b", "String") + " UTF-8"), anchors(model, "Concretization"));
    }

    @Test
    void anAnonymousClassOfAParameterizedInterfaceImplementsItParametrically() throws IOException {
        var model = parse("""
                package p;
                import java.util.Comparator;
                class A {
                    Comparator<String> c = new Comparator<String>() {
                        public int compare(String a, String b) { return 0; }
                    };
                }
                """);
        assertEquals(sorted("Implementation _Anonymous(Comparator) -> Comparator parametric"),
                rows(model, "Implementation"));
        assertEquals(sorted("Inheritance A -> Object", "Inheritance _Anonymous(Comparator) -> Object"),
                rows(model, "Inheritance"));
        assertEquals(sorted("Reference A.<Initializer>() -> Comparator parametric"), rows(model, "Reference"));
        assertEquals(sorted("Concretization [Implementation _Anonymous(Comparator) -> Comparator parametric] T of Comparator by String",
                "Concretization [Reference A.<Initializer>() -> Comparator parametric] T of Comparator by String",
                "Concretization [EntityTyping Attribute A.c -> Comparator parametric] T of Comparator by String"),
                rows(model, "Concretization"));
    }

    @Test
    void aParameterizedSuperclassOfAnAnonymousClassIsAParametricInheritance() throws IOException {
        var model = parse("""
                package p;
                class A {
                    static class Box<T> { }
                    Object o = new Box<Integer>() { };
                }
                """);
        assertEquals(sorted("Inheritance A -> Object", "Inheritance Box -> Object", "Inheritance _Anonymous(Box) -> Box parametric"),
                rows(model, "Inheritance"));
        assertEquals(sorted("Concretization [Inheritance _Anonymous(Box) -> Box parametric] T of Box by Integer",
                "Concretization [Reference A.<Initializer>() -> Box parametric] T of Box by Integer"),
                rows(model, "Concretization"));
    }

    @Test
    void aTypeParameterIsTheTypeArgumentOfAGenericSuperclass() throws IOException {
        var model = parse("package p;\nclass A<T> { }\nclass B<U> extends A<U> { }\n");
        assertEquals(sorted("Concretization [Inheritance B -> A parametric] T of A by U"), rows(model, "Concretization"));
    }

    @Test
    void aNestedArgumentOfASuperclassHasItsTypingWithoutTypedEntity() throws IOException {
        var model = parse("package p;\nimport java.util.*;\nclass A extends HashMap<String, List<Integer>> { }\n");
        assertEquals(sorted("Concretization [Inheritance A -> HashMap parametric] K of HashMap by String",
                "Concretization [Inheritance A -> HashMap parametric] V of HashMap by List",
                "Concretization [EntityTyping (nested) -> List parametric] E of List by Integer"), rows(model, "Concretization"));
        assertEquals(sorted("EntityTyping (nested) -> List parametric"), rows(model, "EntityTyping"));
    }

    @Test
    void anUnresolvedGenericTypeWithoutImportIsStubbedWhereverItIsUsed() throws IOException {
        var model = parse("""
                package p;
                class A extends Missing<String> {
                    Missing<A> f;
                    Missing<A> r(Missing<A> p) {
                        Missing<A> l = new Missing<A>();
                        return l;
                    }
                }
                """);
        assertEquals(sorted("T1 of ParametricClass Missing stub upperBound=Object"), typeParameters(model).stream()
                .filter(row -> row.contains(" Missing ")).toList());
        assertEquals(sorted("Inheritance A -> Missing parametric"),
                rows(model, "Inheritance").stream().filter(row -> row.contains("Missing")).toList());
        assertEquals(sorted("EntityTyping Attribute A.f -> Missing parametric",
                "EntityTyping Parameter A.r(Missing<A>).p -> Missing parametric",
                "EntityTyping LocalVariable A.r(Missing<A>).l -> Missing parametric",
                "EntityTyping Method A.r(Missing<A>) -> Missing parametric"), rows(model, "EntityTyping"));
        assertEquals(sorted("Reference A.r(Missing<A>) -> Missing parametric"), rows(model, "Reference"));
    }

    @Test
    void anArgumentWithNoEntityMakesThePlainAssociation() throws IOException {
        var model = parse("""
                package p;
                import java.util.List;
                import java.util.Map;
                record R(int x) { }
                class A {
                    List<R> records;
                    Map<String, R> mixed;
                    List<String> fine;
                }
                """);
        assertEquals(sorted("EntityTyping Attribute A.records -> List", "EntityTyping Attribute A.mixed -> Map",
                "EntityTyping Attribute A.fine -> List parametric"), rows(model, "EntityTyping"));
        assertEquals(sorted("Concretization [EntityTyping Attribute A.fine -> List parametric] E of List by String"),
                rows(model, "Concretization"));
    }

    @Test
    void aWrongNumberOfArgumentsMakesNoParametricAssociation() throws IOException {
        var model = parse("""
                package p;
                import java.util.List;
                class A {
                    List<String, String> two;
                    List<> none;
                }
                """);
        assertEquals(List.of(), rows(model, "Concretization"));
        assertEquals(List.of(), rows(model, "EntityTyping").stream().filter(row -> row.endsWith(" parametric")).toList());
    }

    @Test
    void anArrayArgumentIsConcretizedByItsElementType() throws IOException {
        var model = parse("package p;\nimport java.util.Map;\nclass A { Map<String, int[]> m; }\n");
        assertEquals(sorted("Concretization [EntityTyping Attribute A.m -> Map parametric] K of Map by String",
                "Concretization [EntityTyping Attribute A.m -> Map parametric] V of Map by int"),
                rows(model, "Concretization"));
    }

    @Test
    void onlyANestedArgumentWrittenInTheSourceHasItsTyping() throws IOException {
        var model = parse("""
                package p;
                import java.util.HashMap;
                import java.util.List;
                import java.util.Map;
                class A {
                    void m() {
                        var inferred = new HashMap<String, List<Integer>>();
                        Map<String, List<Integer>> diamond = null;
                        Map<String, List<Integer>> other = new HashMap<>();
                    }
                }
                """);
        // written: the type of `diamond`, the type of `other`, the creation `new HashMap<String, List<Integer>>()`;
        // inferred (var, diamond): the Concretization has the generic List but no typing
        assertEquals(3, rows(model, "EntityTyping").stream().filter(row -> row.startsWith("EntityTyping (nested)")).count());
        assertEquals(3, rows(model, "Concretization").stream()
                .filter(row -> row.startsWith("Concretization [EntityTyping (nested)")).count());
    }
}
