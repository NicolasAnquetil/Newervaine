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
 * Purpose: the rules of the structural associations the five worked examples do not cover, each on a small
 * program: interface extending two interfaces, implicit Inheritance of an enum, enum implements, anonymous class of
 * a class and of an interface, parameterized and unresolved supertypes; typings of the arrays, varargs, {@code var},
 * constructors, void, enum values; imports (static, on-demand, several top-level types); multi-catch, throw of a
 * variable and the other exception rules.
 * Collaborators: {@link AssociationRows}, {@link MemberRows}, {@link TypeRows}.
 */
class AssociationRulesTest {

    @TempDir
    Path dir;

    private FamixModel parse(String source) throws IOException {
        Path file = dir.resolve("p/A.java");
        Files.createDirectories(file.getParent());
        Files.writeString(file, source);
        return TypeRows.parse(dir);
    }

    /** The rows of the given kinds (a row starts with its kind and a space). */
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

    /** {@code start-end} (bytes from 1, end inclusive) of the first occurrence of {@code text} in an ASCII source. */
    private static String at(String source, String text) {
        int start = source.indexOf(text);
        assertTrue(start >= 0, text);
        return (start + 1) + "-" + (start + text.length());
    }

    /** Like {@link #at}, for the first occurrence of {@code text} after the first occurrence of {@code marker}. */
    private static String at(String source, String marker, String text) {
        int start = source.indexOf(text, source.indexOf(marker));
        assertTrue(start >= 0, text);
        return (start + 1) + "-" + (start + text.length());
    }

    @Test
    void anInterfaceExtendingTwoInterfacesHasTwoInheritancesAndNoImplicitOne() throws IOException {
        String source = """
                package p;
                interface I { }
                interface J { }
                interface K extends I, J { }
                """;
        var model = parse(source);
        assertEquals(sorted("Inheritance K -> I", "Inheritance K -> J"), rows(model, "Inheritance"));
        assertEquals(sorted(
                "Inheritance K -> I p/A.java " + at(source, "K extends", "I") + " UTF-8",
                "Inheritance K -> J p/A.java " + at(source, "K extends", "J") + " UTF-8"),
                anchors(model, "Inheritance"));
        assertEquals(List.of(), rows(model, "Implementation"));
    }

    @Test
    void anEnumInheritsImplicitlyFromJavaLangEnumWithoutAnchor() throws IOException {
        var model = parse("""
                package p;
                enum Color { RED, GREEN }
                """);
        assertEquals(List.of("Inheritance Color -> Enum"), rows(model, "Inheritance"));
        assertEquals(List.of(), anchors(model, "Inheritance"));
    }

    @Test
    void anEnumThatImplementsAnInterfaceHasNoImplementationAndKeepsItsInheritance() throws IOException {
        // Enum has no TCanImplement end (docs/entities/Enum.md): the implements clause gives no association
        var model = parse("""
                package p;
                interface I { }
                enum Color implements I { RED }
                """);
        assertEquals(List.of(), rows(model, "Implementation"));
        assertEquals(List.of("Inheritance Color -> Enum"), rows(model, "Inheritance"));
    }

    @Test
    void anAnonymousClassOfAClassInheritsFromItAndOfAnInterfaceImplementsItAndInheritsFromObject()
            throws IOException {
        String source = """
                package p;
                interface I { }
                class C { }
                class A {
                    Object x = new C() { };
                    Object y = new I() { };
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "Inheritance _Anonymous(C) -> C",
                "Inheritance _Anonymous(I) -> Object",
                "Inheritance C -> Object",
                "Inheritance A -> Object",
                "Implementation _Anonymous(I) -> I"), rows(model, "Inheritance", "Implementation"));
        assertEquals(sorted(
                "Inheritance _Anonymous(C) -> C p/A.java " + at(source, "new C", "C") + " UTF-8",
                "Implementation _Anonymous(I) -> I p/A.java " + at(source, "new I", "I") + " UTF-8"),
                anchors(model, "Inheritance", "Implementation"));
    }

    @Test
    void theBodyOfAnEnumConstantInheritsFromItsEnumWithoutAnchor() throws IOException {
        var model = parse("""
                package p;
                enum E { A { void m() { } }; void m() { } }
                """);
        assertEquals(sorted("Inheritance E -> Enum", "Inheritance _Anonymous(E) -> E"), rows(model, "Inheritance"));
        assertEquals(List.of(), anchors(model, "Inheritance"));
    }

    @Test
    void anAnonymousClassJdtGivesNoBindingIsBuiltFromItsDeclaration() throws IOException {
        // the diamond of an unresolved type, and a body in a lambda cast to an unresolved type: no binding for the class
        var model = parse("""
                package p;
                class A {
                    void diamond() {
                        new LinkedHashMap<>() {{ int x = 1; }
                            int f;
                            void g() { }
                        };
                    }
                    void lambda(Missing m) {
                        lambda((Missing) () -> { throw new IllegalStateException() { }; });
                    }
                }
                """);
        assertEquals(sorted("_Anonymous(IllegalStateException)", "_Anonymous(LinkedHashMap)"),
                model.repository().all(org.moosetechnology.model.famix.famixjavaentities.Class.class).stream()
                        .map(c -> c.getName()).filter(name -> name.startsWith("_Anonymous")).sorted().toList());
        assertEquals(sorted("Inheritance A -> Object", "Inheritance _Anonymous(LinkedHashMap) -> LinkedHashMap",
                "Inheritance _Anonymous(IllegalStateException) -> IllegalStateException"), rows(model, "Inheritance"));
        // its members and the local variable of its initialization block are built from the declarations
        assertEquals(List.of("Attribute _Anonymous(LinkedHashMap).f | package",
                        "Initializer _Anonymous(LinkedHashMap).<Initializer>() | name=<Initializer> block",
                        "LocalVariable _Anonymous(LinkedHashMap).<Initializer>().x |",
                        "Method _Anonymous(LinkedHashMap).g() | name=g package"),
                MemberRows.rows(model).stream().filter(row -> row.contains("_Anonymous(LinkedHashMap)")).toList());
    }

    @Test
    void aTypeWrittenInABodyJdtDidNotResolveIsTheTypeTheCompilerFinds() throws IOException {
        Files.createDirectories(dir.resolve("p"));
        Files.createDirectories(dir.resolve("q"));
        Files.createDirectories(dir.resolve("r"));
        Files.writeString(dir.resolve("p/Same.java"), "package p;\npublic class Same { }\n");
        Files.writeString(dir.resolve("q/Imp.java"), "package q;\npublic class Imp { }\n");
        Files.writeString(dir.resolve("r/Demand.java"), "package r;\npublic class Demand { }\n");
        // each type is written once where JDT resolves it, and once in the body of a lambda cast to an unresolved type
        var model = parse("""
                package p;
                import q.Imp;
                import r.*;
                class A {
                    void meth(Missing m) { }
                    void bug() {
                        IllegalStateException e1 = new IllegalStateException();
                        Object o1 = null;
                        String s1 = null;
                        Same same1 = null;
                        Imp imp1 = null;
                        Demand demand1 = null;
                        meth((Missing) () -> {
                            IllegalStateException e2 = null;
                            Object o2 = null;
                            String s2 = null;
                            Same same2 = null;
                            Imp imp2 = null;
                            Demand demand2 = null;
                            Unknown unknown = null;
                            java.util.List<String> list = null;
                        });
                    }
                }
                """);
        List<String> names = model.repository().all(org.moosetechnology.model.famix.famixjavaentities.Type.class).stream()
                .map(type -> ((org.moosetechnology.model.famix.famixtraits.TNamedEntity) type).getName())
                .sorted().toList();
        // one entity per type: the second use of each is the same entity (no stub without package next to it)
        for (String name : List.of("IllegalStateException", "Object", "String", "Same", "Imp", "Demand", "List")) {
            assertEquals(1, names.stream().filter(name::equals).count(), name);
        }
        assertEquals(1, names.stream().filter("Unknown"::equals).count()); // really unresolved: the stub of the source name
        assertEquals(1, model.repository().all(org.moosetechnology.model.famix.famixjavaentities.Exception.class).stream()
                .filter(type -> type.getName().equals("IllegalStateException") && type.getTypeContainer() != null).count());
    }

    @Test
    void aTypeWrittenWithNoBindingIsLookedUpFromItsOwnUnit() throws IOException {
        for (String pack : List.of("a", "b")) {
            Files.createDirectories(dir.resolve(pack));
            Files.writeString(dir.resolve(pack + "/Helper.java"), "package " + pack + ";\npublic class Helper { }\n");
            Files.writeString(dir.resolve(pack + "/User.java"), "package " + pack + ";\n"
                    + "class User {\n  void meth(Missing m) { }\n  void bug() {\n"
                    + "    meth((Missing) () -> { Helper in" + pack + " = null; });\n  }\n}\n");
        }
        var model = TypeRows.parse(dir);
        var variables = model.repository().all(org.moosetechnology.model.famix.famixjavaentities.LocalVariable.class);
        assertEquals(2, variables.size());
        for (var variable : variables) {
            String pack = variable.getName().substring(2);
            var helper = (org.moosetechnology.model.famix.famixjavaentities.Class) variable.getTyping().getDeclaredType();
            assertEquals("Helper", helper.getName());
            assertEquals(pack, ((org.moosetechnology.model.famix.famixtraits.TNamedEntity) helper.getTypeContainer()).getName());
            assertEquals(false, Boolean.TRUE.equals(helper.getIsStub()));
        }
        assertEquals(2, model.repository().all(org.moosetechnology.model.famix.famixjavaentities.Class.class).stream()
                .filter(type -> type.getName().equals("Helper")).count());
    }

    @Test
    void aParameterizedSupertypeGivesTheParametricAssociationAnchoredWithItsTypeArguments() throws IOException {
        String source = """
                package p;
                import java.util.List;
                class A extends java.util.ArrayList<String> implements Comparable<A>, List<String> { }
                """;
        var model = parse(source);
        assertEquals(sorted("Inheritance A -> ArrayList parametric", "Implementation A -> Comparable parametric",
                "Implementation A -> List parametric"), rows(model, "Inheritance", "Implementation"));
        assertEquals(sorted(
                "Inheritance A -> ArrayList parametric p/A.java " + at(source, "java.util.ArrayList<String>") + " UTF-8",
                "Implementation A -> Comparable parametric p/A.java " + at(source, "Comparable<A>") + " UTF-8",
                "Implementation A -> List parametric p/A.java " + at(source, "implements", "List<String>") + " UTF-8"),
                anchors(model, "Inheritance", "Implementation"));
        // the Concretizations are in GenericsRulesTest
    }

    @Test
    void unresolvedSupertypesGetTheirStubKindFromTheClause() throws IOException {
        var model = parse("""
                package p;
                class A extends lib.Base implements lib.Api { }
                interface B extends lib.Other { }
                """);
        assertEquals(sorted("Inheritance A -> Base", "Implementation A -> Api", "Inheritance B -> Other"),
                rows(model, "Inheritance", "Implementation").stream().filter(r -> !r.endsWith("Object")).toList());
    }

    @Test
    void anArrayOrVarargsIsTypedByItsElementTypeAnchoredOnTheTypeAsWritten() throws IOException {
        String source = """
                package p;
                class A {
                    int[] a;
                    String[][] b;
                    void m(int... rest) { }
                    long c[];
                }
                """;
        var model = parse(source);
        assertEquals(sorted(
                "EntityTyping Attribute A.a -> int", "EntityTyping Attribute A.b -> String",
                "EntityTyping Attribute A.c -> long", "EntityTyping Method A.m(int...) -> void",
                "EntityTyping Parameter A.m(int...).rest -> int"), rows(model, "EntityTyping"));
        assertEquals(sorted(
                "EntityTyping Attribute A.a -> int p/A.java " + at(source, "int[]") + " UTF-8",
                "EntityTyping Attribute A.b -> String p/A.java " + at(source, "String[][]") + " UTF-8",
                "EntityTyping Attribute A.c -> long p/A.java " + at(source, "long") + " UTF-8",
                "EntityTyping Method A.m(int...) -> void p/A.java " + at(source, "void") + " UTF-8",
                "EntityTyping Parameter A.m(int...).rest -> int p/A.java " + at(source, "m(int", "int") + " UTF-8"),
                anchors(model, "EntityTyping"));
    }

    @Test
    void aVarVariableIsTypedByTheInferredTypeAnchoredOnVar() throws IOException {
        String source = """
                package p;
                class A {
                    void m(java.util.List<String> xs) {
                        var s = "a";
                        var n = 1;
                        var l = xs;
                        for (var x : xs) { }
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("EntityTyping LocalVariable A.m(List<String>).s -> String",
                "EntityTyping LocalVariable A.m(List<String>).n -> int",
                "EntityTyping LocalVariable A.m(List<String>).l -> List parametric",
                "EntityTyping LocalVariable A.m(List<String>).x -> String",
                "EntityTyping Parameter A.m(List<String>).xs -> List parametric",
                "EntityTyping Method A.m(List<String>) -> void"), rows(model, "EntityTyping"));
        assertEquals("EntityTyping LocalVariable A.m(List<String>).s -> String p/A.java " + at(source, "var") + " UTF-8",
                anchors(model, "EntityTyping").stream().filter(r -> r.contains(".s ")).findFirst().orElseThrow());
    }

    @Test
    void aConstructorAndAnInitializerHaveNoTypingAndAnEnumValueIsTypedByItsEnum() throws IOException {
        var model = parse("""
                package p;
                class A {
                    int x = 1;
                    A() { }
                    A(int a) { }
                    static { }
                }
                enum E { ONE, TWO }
                """);
        // an EnumValue is typed by its enum, with no anchor (nothing is written)
        assertEquals(sorted("EntityTyping Attribute A.x -> int", "EntityTyping Parameter A.A(int).a -> int",
                "EntityTyping EnumValue E.ONE -> E", "EntityTyping EnumValue E.TWO -> E"),
                rows(model, "EntityTyping"));
        assertEquals(List.of(), anchors(model, "EntityTyping").stream().filter(r -> r.contains("EnumValue")).toList());
    }

    @Test
    void aMultiCatchParameterHasNoTypingAndAnImplicitLambdaParameterIsTypedByItsInferredTypeOnItsName() throws IOException {
        String source = """
                package p;
                class A {
                    void m() {
                        try { } catch (IllegalStateException | IllegalArgumentException e) { }
                        java.util.function.Function<String, Integer> f = s -> 1;
                        java.util.function.Function<String, Integer> g = (String t) -> 1;
                    }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("EntityTyping LocalVariable A.m().f -> Function parametric",
                "EntityTyping LocalVariable A.m().g -> Function parametric", "EntityTyping LocalVariable A.m().t -> String",
                "EntityTyping LocalVariable A.m().s -> String", "EntityTyping Method A.m() -> void"),
                rows(model, "EntityTyping"));
        assertTrue(anchors(model, "EntityTyping").contains(
                "EntityTyping LocalVariable A.m().s -> String p/A.java " + at(source, "s ->", "s") + " UTF-8"));
    }

    @Test
    void aDeclaratorEachHasItsTypingAndATypeVariableIsTypedByItsTypeParameter() throws IOException {
        String source = """
                package p;
                class A<T> {
                    int a, b;
                    T t;
                    lib.Missing[] m;
                    T get() { return t; }
                }
                """;
        var model = parse(source);
        assertEquals(sorted("EntityTyping Attribute A.a -> int", "EntityTyping Attribute A.b -> int",
                "EntityTyping Attribute A.m -> Missing", "EntityTyping Attribute A.t -> T",
                "EntityTyping Method A.get() -> T"), rows(model, "EntityTyping"));
        assertEquals(sorted(
                "EntityTyping Attribute A.a -> int p/A.java " + at(source, "int") + " UTF-8",
                "EntityTyping Attribute A.b -> int p/A.java " + at(source, "int") + " UTF-8",
                "EntityTyping Attribute A.m -> Missing p/A.java " + at(source, "lib.Missing[]") + " UTF-8",
                "EntityTyping Attribute A.t -> T p/A.java " + at(source, "T t", "T") + " UTF-8",
                "EntityTyping Method A.get() -> T p/A.java " + at(source, "T get", "T") + " UTF-8"),
                anchors(model, "EntityTyping"));
    }

    @Test
    void aFileWithTwoTopLevelTypesGivesOneImportPerTypeAndPerDeclaration() throws IOException {
        String source = """
                package p;
                import java.util.List;
                import java.util.Map;
                class A { }
                interface B { }
                enum C { X }
                """;
        var model = parse(source);
        assertEquals(sorted("Import A -> List", "Import B -> List", "Import C -> List", "Import A -> Map",
                "Import B -> Map", "Import C -> Map"), rows(model, "Import"));
        assertEquals(sorted(
                "Import A -> List p/A.java " + at(source, "import java.util.List;") + " UTF-8",
                "Import B -> List p/A.java " + at(source, "import java.util.List;") + " UTF-8",
                "Import C -> List p/A.java " + at(source, "import java.util.List;") + " UTF-8",
                "Import A -> Map p/A.java " + at(source, "import java.util.Map;") + " UTF-8",
                "Import B -> Map p/A.java " + at(source, "import java.util.Map;") + " UTF-8",
                "Import C -> Map p/A.java " + at(source, "import java.util.Map;") + " UTF-8"), anchors(model, "Import"));
    }

    @Test
    void staticImportsImportTheTypeThatDeclaresTheMember() throws IOException {
        String source = """
                package p;
                import static java.lang.Math.abs;
                import static java.lang.Math.*;
                import static java.util.Map.Entry;
                class A { }
                """;
        var model = parse(source);
        assertEquals(sorted("Import A -> Math", "Import A -> Math", "Import A -> Map"), rows(model, "Import"));
        assertEquals(sorted(
                "Import A -> Math p/A.java " + at(source, "import static java.lang.Math.abs;") + " UTF-8",
                "Import A -> Math p/A.java " + at(source, "import static java.lang.Math.*;") + " UTF-8",
                "Import A -> Map p/A.java " + at(source, "import static java.util.Map.Entry;") + " UTF-8"),
                anchors(model, "Import"));
    }

    @Test
    void aStaticImportOfASimpleNameIsAnInvalidImportOfThatType() throws IOException {
        // `import static Foo;` (no member: invalid source JDT parses with a SimpleName): the name is taken as the type
        var model = parse("package p;\nimport static Foo;\nclass A { }\n");
        assertEquals(sorted("Import A -> Foo"), rows(model, "Import"));
    }

    @Test
    void anOnDemandImportImportsThePackageOrTheType() throws IOException {
        String source = """
                package p;
                import java.util.*;
                import java.util.Map.*;
                import q.*;
                class A { }
                """;
        Files.createDirectories(dir.resolve("q"));
        Files.writeString(dir.resolve("q/B.java"), "package q;\npublic class B { }\n");
        var model = parse(source);
        assertEquals(sorted("Import A -> Package:java.util", "Import A -> Map", "Import A -> Package:q"),
                rows(model, "Import"));
        // the declared package q is not turned into a stub
        assertEquals(false, ExamplePackages.packagesOf(model).get("q"));
        assertEquals(true, ExamplePackages.packagesOf(model).get("java.util"));
    }

    @Test
    void unresolvedImportsGiveTheStubAndAnAnnotationTypeIsNotImportable() throws IOException {
        Files.createDirectories(dir.resolve("q"));
        Files.writeString(dir.resolve("q/Marker.java"), "package q;\npublic @interface Marker { }\n");
        var model = parse("""
                package p;
                import lib.Missing;
                import lib.other.*;
                import static lib.Statics.go;
                import q.Marker;
                class A { }
                """);
        assertEquals(sorted("Import A -> Missing", "Import A -> Package:lib.other", "Import A -> Statics"),
                rows(model, "Import"));
    }

    @Test
    void aMultiCatchCatchesEachAlternativeAndTheSameExceptionIsListedOnce() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m() {
                        try { } catch (IllegalStateException | IllegalArgumentException e) { }
                        try { } catch (IllegalStateException e) { }
                    }
                }
                """);
        assertEquals(sorted("Method A.m() catches IllegalStateException", "Method A.m() catches IllegalArgumentException"),
                rows(model, "Method"));
    }

    @Test
    void aThrowOfAVariableThrowsItsStaticTypeAndATypeVariableIsItsTypeParameter() throws IOException {
        var model = parse("""
                package p;
                class A<E extends Exception> {
                    void m(RuntimeException r, Throwable t, E e) throws E {
                        if (r == null) throw r;
                        if (t == null) throw t;
                        throw e;
                    }
                    void n() {
                        throw new IllegalStateException("x");
                    }
                }
                """);
        assertEquals(sorted("Method A.m(RuntimeException, Throwable, E) declares E",
                "Method A.m(RuntimeException, Throwable, E) throws E",
                "Method A.m(RuntimeException, Throwable, E) throws RuntimeException",
                "Method A.m(RuntimeException, Throwable, E) throws Throwable",
                "Method A.n() throws IllegalStateException"), rows(model, "Method"));
    }

    @Test
    void theBodyOfALambdaCountsForTheEnclosingMethodAndAnAnonymousMethodForItself() throws IOException {
        var model = parse("""
                package p;
                class A {
                    Runnable field = () -> { throw new IllegalStateException(); };
                    void m() throws java.io.IOException {
                        Runnable r = () -> { try { } catch (IllegalArgumentException e) { } };
                        Runnable a = new Runnable() {
                            public void run() { throw new UnsupportedOperationException(); }
                        };
                    }
                    A() throws Exception { }
                    static { try { } catch (Error e) { } }
                }
                """);
        assertEquals(sorted(
                "Method A.<Initializer>() throws IllegalStateException",
                "Method A.<Initializer>() catches Error",
                "Method A.m() declares IOException",
                "Method A.m() catches IllegalArgumentException",
                "Method _Anonymous(Runnable).run() throws UnsupportedOperationException",
                "Method A.A() declares Exception"), rows(model, "Method"));
    }

    @Test
    void unresolvedExceptionTypesAreExceptionStubs() throws IOException {
        var model = parse("""
                package p;
                class A {
                    void m(lib.Gone g) throws lib.Missing {
                        try { } catch (lib.Other e) { throw e; }
                        throw new lib.Boom();
                    }
                }
                """);
        assertEquals(sorted("Method A.m(Gone) declares Missing", "Method A.m(Gone) catches Other",
                "Method A.m(Gone) throws Other", "Method A.m(Gone) throws Boom"), rows(model, "Method"));
    }

    @Test
    void anExpressionWithoutTypeGivesNoAssociationAndNoFailure() throws IOException {
        // rule for the expression-based associations: no type binding, no association (never an NPE)
        var model = parse("""
                package p;
                class A {
                    void m() {
                        for (var z : lib.items()) { }
                        throw undefinedVar;
                    }
                    void n() {
                        throw foo();
                    }
                }
                """);
        assertEquals(List.of(), rows(model, "Method").stream().filter(r -> r.contains(" throws ")).toList());
        assertEquals(List.of("EntityTyping Method A.m() -> void", "EntityTyping Method A.n() -> void"),
                rows(model, "EntityTyping"));
    }

    @Test
    void varIsNeverTypedFromARecoveredBinding() throws IOException {
        String source = """
                package p;
                class A {
                    void m() {
                        var x = new Unk();
                        var y = lib.make();
                        var w = lib.Other.make();
                    }
                }
                """;
        var model = parse(source);
        // x: the stub Unk, the type of the creation, anchored on var; y and w: unknown, no typing
        assertEquals(sorted("EntityTyping LocalVariable A.m().x -> Unk", "EntityTyping Method A.m() -> void"),
                rows(model, "EntityTyping"));
        assertTrue(anchors(model, "EntityTyping").contains(
                "EntityTyping LocalVariable A.m().x -> Unk p/A.java " + at(source, "var") + " UTF-8"));
    }

    @Test
    void anInvalidKindIsReportedOnStderrAndSkipped() throws IOException {
        var err = new java.io.ByteArrayOutputStream();
        var saved = System.err;
        FamixModel model;
        try {
            System.setErr(new java.io.PrintStream(err));
            model = parse("""
                    package p;
                    class B { }
                    class A implements B {
                        void m() throws B { }
                    }
                    """);
        } finally {
            System.setErr(saved);
        }
        assertEquals(List.of(), rows(model, "Implementation"));
        assertEquals(List.of(), rows(model, "Method").stream().filter(r -> r.contains(" declares ")).toList());
        String report = err.toString();
        assertTrue(report.contains("p/A.java:3: cannot implement B"), report);
        assertTrue(report.contains("p/A.java:4: B is not throwable"), report);
    }

    @Test
    void aClassObjectAnalysedFromSourceHasNoImplicitSuperclass() throws IOException {
        var model = parse("""
                package java.lang;
                public class Object { }
                """);
        assertEquals(List.of(), rows(model, "Inheritance"));
    }

    @Test
    void aStaticImportOfANestedMemberImportsTheNestedType() throws IOException {
        var model = parse("""
                package p;
                import static java.util.Map.Entry.comparingByKey;
                class A { }
                """);
        assertEquals(List.of("Import A -> Entry"), rows(model, "Import"));
    }

    @Test
    void aDuplicatedImportLineGivesTwoImports() throws IOException {
        String source = """
                package p;
                import java.util.List;
                import java.util.List;
                class A { }
                """;
        var model = parse(source);
        assertEquals(List.of("Import A -> List", "Import A -> List"), rows(model, "Import"));
    }
}
