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
}
