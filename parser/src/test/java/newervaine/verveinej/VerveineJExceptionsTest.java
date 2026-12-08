package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Enum;
import org.moosetechnology.model.famix.famixjavaentities.Exception;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Exceptions (#64), on resources/exceptions.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJExceptionsTest {

    private final FamixModel model = parse("exceptions");

    private static <T> T firstOf(java.util.Collection<T> collection) {
        return collection.iterator().next();
    }

    @Test
    void testDeclaredExceptions() {
        Method meth = detect(model, Method.class, "lire");
        assertNotNull(meth);

        Exception excepClass = detect(model, Exception.class, "ReadException");
        assertNotNull(excepClass);

        assertEquals(1, meth.getDeclaredExceptions().size());
        Exception exD = (Exception) firstOf(meth.getDeclaredExceptions());
        assertSame(meth, firstOf(exD.getDeclaringEntities()));
        assertSame(excepClass, exD);
    }

    @Test
    void testThrownExceptions() {
        Method meth = detect(model, Method.class, "lire");
        assertNotNull(meth);

        assertEquals(1, meth.getThrownExceptions().size());
        Exception exT = (Exception) firstOf(meth.getThrownExceptions());
        assertSame(meth, firstOf(exT.getThrowingEntities()));

        assertSame(detect(model, Exception.class, "ReadException"), exT);
    }

    @Test
    void testCaughtExceptions() {
        Method meth = detect(model, Method.class, "lire");
        assertNotNull(meth);

        assertEquals(1, meth.getCaughtExceptions().size());
        Exception exC = (Exception) firstOf(meth.getCaughtExceptions());
        assertSame(meth, firstOf(exC.getCatchingEntities()));

        assertSame(detect(model, Exception.class, "IOException"), exC);
    }

    @Test
    void testGenericExceptions() {
        Method meth = detect(model, Method.class, "doThrow");
        assertNotNull(meth);

        assertEquals(1, meth.getDeclaredExceptions().size());
        TypeParameter exD = (TypeParameter) firstOf(meth.getDeclaredExceptions());
        assertSame(meth.getParentType(), exD.getGenericEntity());
        assertEquals("T", exD.getName());
    }

    @Test
    void testExceptionCanHaveInnerEnumerationExcept() {
        Enum typeEnum = detect(model, Enum.class, "Type");
        assertNotNull(typeEnum);

        Exception localException = detect(model, Exception.class, "LocalException");
        assertNotNull(localException);

        assertEquals(localException, typeEnum.getTypeContainer());
    }

    @Test
    void testAnnotedExceptionCanExist() {
        Exception annotedException = detect(model, Exception.class, "AnnotedException");
        assertEquals(1, annotedException.getAnnotationInstances().size());
    }

    @Test
    void testExceptionInDefineMethodAfterInnerException() {
        Exception anException = detect(model, Exception.class, "InDefineMethodAfterInnerException");
        assertNotNull(anException);
        assertEquals("DefineMethodAfterInnerException", ((TNamedEntity) anException.getTypeContainer()).getName());
        // Assert that after the declaration of an exception, we still can create method in a class
        Method methodAfterException = detect(model, Method.class, "methodAfterException");
        assertEquals("DefineMethodAfterInnerException", ((TNamedEntity) methodAfterException.getParentType()).getName());
    }

    @Test
    void testSubException() {
        Exception anException = detect(model, Exception.class, "MInnerException");
        Exception aReadException = detect(model, Exception.class, "MRead");
        Exception aWriteException = detect(model, Exception.class, "MWrite");
        Exception aReadWriteException = detect(model, Exception.class, "MReadWrite");

        assertNotNull(anException);
        assertNotNull(aReadException);
        assertNotNull(aWriteException);
        assertNotNull(aReadWriteException);
        assertEquals(aReadException.getTypeContainer(), anException);
        assertEquals(aWriteException.getTypeContainer(), anException);
        assertEquals(aReadWriteException.getTypeContainer(), anException);
    }

    @Test
    void testExpressionInThrow() {
        Method throwerMethod = detect(model, Method.class, "throwerMethod");
        Exception declaredException = detect(model, Exception.class, "AnnotedException");

        assertNotNull(throwerMethod);
        assertNotNull(declaredException);

        assertEquals(1, throwerMethod.getThrownExceptions().size());
        assertEquals(declaredException, firstOf(throwerMethod.getThrownExceptions()));
    }

    @Test
    void testStubExpressionInThrow() {
        Method throwerMethod = detect(model, Method.class, "throwerOfStub");
        assertNotNull(throwerMethod);

        // VerveineJ expected 1 thrown exception, a stub `Throwable`, for `throw getStubException();` (a call that
        // resolves to nothing); an expression whose type is unknown gives no association (README, structural
        // associations, rules for every association built from an expression)
        assertEquals(0, throwerMethod.getThrownExceptions().size());
    }

    @Test
    void testThrowingUnionTypeException() {
        Method throwerMethod = detect(model, Method.class, "unionTypeThrower");

        assertNotNull(throwerMethod);

        assertEquals(1, throwerMethod.getThrownExceptions().size());
        assertEquals("Throwable", ((TNamedEntity) firstOf(throwerMethod.getThrownExceptions())).getName());
    }

    @Test
    void testLoadExceptionWithoutThrow() {
        FamixModel single = parse("exceptions/OurRuntimeException.java");

        // VerveineJ (`-jdkMode -1.7`, no JDK) expected a Class: RuntimeException is not available, so it did not
        // know it is throwable. Here the JDK is always there: a class whose superclass chain reaches Throwable is an
        // Exception (README, types and stubs)
        assertNotNull(detect(single, Exception.class, "OurRuntimeException"));
    }

    @Test
    void testTransformNormalClassToException() {
        FamixModel two = parse(List.of("exceptions/OurRuntimeException.java", "exceptions/OurRuntimeExceptionThrower.java"));

        Exception e = detect(two, Exception.class, "OurRuntimeException");
        assertNotNull(e);

        // the comments are on the exception
        assertFalse(e.getComments().isEmpty());
        assertEquals(e, ((Comment) firstOf(e.getComments())).getCommentedEntity());
    }
}
