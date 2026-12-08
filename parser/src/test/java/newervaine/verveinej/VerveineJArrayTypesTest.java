package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixtraits.*;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_ArrayTypes (#64), on resources/arraytypes.
 * VerveineJ models an array as a use of a ParametricClass java.lang.Array of the element type; here an array has
 * no entity and is typed by its element type (README, structural associations: arrays and varargs; PrimitiveType.md),
 * so each test asserts that plain typing.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJArrayTypesTest {

    private final FamixModel model = parse("arraytypes");

    @Test
    void testLoadArrayAttributeCreatesJavaLangArrayClass() {
        // VerveineJ expected a ParametricClass java.lang.Array with one type parameter: no entity for an array here
        assertNull(detect(model, ParametricClass.class, "Array"));
        assertNull(detect(model, Class.class, "Array"));
    }

    @Test
    void testArrayAttributeIsParametric() {
        Attribute objectArray = detect(model, Attribute.class, "objectArrayAttribute");

        // VerveineJ expected a ParametricEntityTyping to Array; here a plain EntityTyping to the element type
        assertEquals(EntityTyping.class, objectArray.getTyping().getClass());
        assertEquals(detect(model, Class.class, "Object"), objectArray.getTyping().getDeclaredType());
    }

    /** VerveineJ expected a Concretization of Array's type parameter by Object; here the typing is to Object itself. */
    private void assertTypeArgumentIsObject(TEntityTyping typing) {
        assertEquals(EntityTyping.class, typing.getClass());
        assertEquals(detect(model, Class.class, "Object"), typing.getDeclaredType());
    }

    @Test
    void testArrayAttributeTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, Attribute.class, "objectArrayAttribute").getTyping());
    }

    @Test
    void testArrayParameterTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, Parameter.class, "objectArrayParameter").getTyping());
    }

    @Test
    void testArrayVarArgParameterTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, Parameter.class, "varArgObjectArrayParameter").getTyping());
    }

    @Test
    void testArrayLocalTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, LocalVariable.class, "objectArrayLocal").getTyping());
    }

    @Test
    void testArrayInStaticInitializerTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, LocalVariable.class, "objectArrayInStaticInitializer").getTyping());
    }

    @Test
    void testArrayReturnTypeParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, Method.class, "methodWithArrayReturn").getTyping());
    }

    @Test
    void testArrayReturnTypeAtEndParameterIsBoundToObject() {
        assertTypeArgumentIsObject(detect(model, Method.class, "methodWithArrayReturn2").getTyping());
    }
}
