package newervaine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the rows of the Methods, Initializers, Attributes, EnumValues, AnnotationTypeAttributes, Parameters,
 * LocalVariables and ImplicitVariables of the five worked examples (docs/examples), with their anchors (S rows):
 * name, signature, visibility, modifiers, kind, container (parentType, parentEnum, parentBehaviouralEntity), isStub.
 * Left for later slices (as in the examples): the typings, the associations, the stored metrics, the exceptions
 * of a method, the annotation instances, the TypeParameters.
 * Collaborators: {@link MemberRows}.
 */
class ExampleMembersTest {

    private static void check(String example, Set<String> expectedRows, Set<String> expectedAnchors)
            throws IOException {
        var model = TypeRows.parse(ExamplePackages.example(example));
        // sorted lists, not sets: an entity created twice would show as a duplicate row
        assertEquals(new ArrayList<>(new TreeSet<>(expectedRows)), MemberRows.rows(model));
        assertEquals(new ArrayList<>(new TreeSet<>(expectedAnchors)), MemberRows.anchorRows(model));
    }

    @Test
    void basicClass() throws IOException {
        String file = "shop/Counter.java";
        check("01-basic-class", Set.of(
                "Attribute Counter.count | private",
                "Attribute Counter.label | private final",
                "Method Counter.Counter(String) | name=Counter public",
                "Method Counter.next() | name=next public",
                "Method Counter.describe() | name=describe public",
                "Initializer Counter.<Initializer>() | name=<Initializer>",
                "Method String.trim() | name=trim stub",
                "Parameter Counter.Counter(String).label |",
                "ImplicitVariable Counter.Counter(String).this |"),
                Set.of("Attribute Counter.count " + file + " 43-64 UTF-8",
                        "Attribute Counter.label " + file + " 70-96 UTF-8",
                        "Method Counter.Counter(String) " + file + " 103-166 UTF-8",
                        "Method Counter.next() " + file + " 173-246 UTF-8",
                        "Method Counter.describe() " + file + " 253-313 UTF-8",
                        "Parameter Counter.Counter(String).label " + file + " 118-129 UTF-8",
                        "ImplicitVariable Counter.Counter(String).this " + file + " 142-145 UTF-8"));
    }

    @Test
    void inheritanceInterfaces() throws IOException {
        String named = "zoo/Named.java";
        String animal = "zoo/Animal.java";
        check("02-inheritance-interfaces", Set.of(
                "Method Named.name() | name=name public abstract",
                "Method Animal.sound() | name=sound public abstract",
                "Method Dog.name() | name=name public",
                "Method Dog.sound() | name=sound public",
                "Method Object.toString() | name=toString stub",
                "Method System.lineSeparator() | name=lineSeparator stub static",
                "ImplicitVariable Dog.name().super |"),
                Set.of("Method Named.name() " + named + " 44-57 UTF-8",
                        "Method Animal.sound() " + animal + " 89-119 UTF-8",
                        "Method Dog.name() " + animal + " 155-215 UTF-8",
                        "Method Dog.sound() " + animal + " 222-289 UTF-8",
                        "ImplicitVariable Dog.name().super " + animal + " 193-197 UTF-8"));
    }

    @Test
    void generics() throws IOException {
        String file = "util/Box.java";
        check("03-generics", Set.of(
                "Attribute Box.value | private",
                "Attribute Box.items | private",
                "Method Box.get() | name=get public",
                "ParametricMethod Box.pick(R) | name=pick public",
                "Method Box.count() | name=count public",
                "Method List.size() | name=size stub",
                "Parameter Box.pick(R).other |"),
                Set.of("Attribute Box.value " + file + " 81-96 UTF-8",
                        "Attribute Box.items " + file + " 102-123 UTF-8",
                        "Method Box.get() " + file + " 130-173 UTF-8",
                        "ParametricMethod Box.pick(R) " + file + " 180-235 UTF-8",
                        "Method Box.count() " + file + " 242-296 UTF-8",
                        "Parameter Box.pick(R).other " + file + " 198-204 UTF-8"));
    }

    @Test
    void annotationsExceptions() throws IOException {
        String retry = "app/Retry.java";
        String job = "app/Job.java";
        check("04-annotations-exceptions", Set.of(
                "AnnotationTypeAttribute Retry.times |",
                "AnnotationTypeAttribute Retry.reason |",
                "Method Job.run() | name=run public synchronized",
                "Method Job.work() | name=work package",
                "Method JobException.JobException() | name=JobException package",
                "LocalVariable Job.run().e |"),
                Set.of("AnnotationTypeAttribute Retry.times " + retry + " 45-56 UTF-8",
                        "AnnotationTypeAttribute Retry.reason " + retry + " 62-92 UTF-8",
                        "Method Job.run() " + job + " 38-243 UTF-8",
                        "Method Job.work() " + job + " 250-264 UTF-8",
                        "Method JobException.JobException() " + job + " 312-329 UTF-8",
                        "LocalVariable Job.run().e " + job + " 164-186 UTF-8"));
    }

    @Test
    void lambdasInnerClasses() throws IOException {
        String file = "ui/Outer.java";
        check("05-lambdas-inner-classes", Set.of(
                "Attribute Outer.total | private",
                "Method Inner.bump() | name=bump package",
                "Method Outer.run() | name=run package",
                "Method _Anonymous(Runnable).run() | name=run public",
                "Method Runnable.run() | name=run stub",
                "LocalVariable Outer.run().r |",
                "LocalVariable Outer.run().a |"),
                Set.of("Attribute Outer.total " + file + " 39-56 UTF-8",
                        "Method Inner.bump() " + file + " 114-167 UTF-8",
                        "Method Outer.run() " + file + " 180-359 UTF-8",
                        "Method _Anonymous(Runnable).run() " + file + " 305-325 UTF-8",
                        "LocalVariable Outer.run().r " + file + " 225-252 UTF-8",
                        "LocalVariable Outer.run().a " + file + " 263-335 UTF-8"));
    }
}
