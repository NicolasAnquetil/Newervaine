package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.Collection;
import java.util.Iterator;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Generics (#64), on resources/generics. The metamodel has no
 * entity for a wildcard: the type argument of `? extends X` and of `? super X` is X (README, generics).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJGenericsTest {

    private final FamixModel model = parse("generics");

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

    @Test
    void testBasicWildcard() {
        Method methodWithWildcardParam = detect(model, Method.class, "sumListElementsWildcard");
        assertNotNull(methodWithWildcardParam);
        assertEquals(1, methodWithWildcardParam.getParameters().size());

        Parameter param = (Parameter) firstOf(methodWithWildcardParam.getParameters());
        ParametricInterface list = (ParametricInterface) param.getDeclaredType();

        Collection<TConcretization> concretizations = ((ParametricEntityTyping) param.getTyping()).getConcretizations();
        assertEquals(1, concretizations.size());
        // VerveineJ expected a Wildcard entity with an upper bound `Number`; the argument is `Number` itself
        // (README, generics, Concretization: a wildcard is its bound)
        assertSame(Class.class, firstOf(concretizations).getTypeArgument().getClass());
        assertEquals("Number", ((Class) firstOf(concretizations).getTypeArgument()).getName());

        assertEquals(firstOf(concretizations).getTypeParameter(), firstOf(list.getTypeParameters()));
    }

    @Test
    void testWildcardWithLowerBound() {
        Method methodWithWildcardParam = detect(model, Method.class, "sumListElementsWildcardLowerBounded");
        assertNotNull(methodWithWildcardParam);
        assertEquals(1, methodWithWildcardParam.getParameters().size());

        Parameter param = (Parameter) firstOf(methodWithWildcardParam.getParameters());

        Collection<TConcretization> concretizations = ((ParametricEntityTyping) param.getTyping()).getConcretizations();
        assertEquals(1, concretizations.size());
        // VerveineJ expected a Wildcard entity with a lower bound and no upper bound; `? super Number` is `Number`
        // (README, generics, Concretization: a wildcard is its bound)
        assertSame(Class.class, firstOf(concretizations).getTypeArgument().getClass());
        assertEquals("Number", ((Class) firstOf(concretizations).getTypeArgument()).getName());
    }

    @Test
    void testParametricEntityTyping() {
        ParametricClass classE = first(model, ParametricClass.class, "E");
        assertNotNull(classE);

        // VerveineJ also checks the default constructor of E, invoked by `new E<Integer>()`: it has no entity
        // (Method.md, decision on #18)
        assertNull(detect(model, Method.class, "E"));

        TypeParameter t = (TypeParameter) firstOf(classE.getTypeParameters());
        // the typing of `e` and the Reference of `new E<Integer>()`
        assertEquals(2, t.getConcretizations().size());
        assertEquals(classE, t.getTypeContainer());

        Method main = detect(model, Method.class, "main");
        assertNotNull(main);
        LocalVariable e = (LocalVariable) firstOf(main.getLocalVariables());
        assertNotNull(e);
        assertEquals(classE, e.getDeclaredType());
        assertEquals(1, ((ParametricEntityTyping) e.getTyping()).getConcretizations().size());

        Concretization concretization = (Concretization) firstOf(((ParametricEntityTyping) e.getTyping()).getConcretizations());
        assertEquals(concretization.getTypeParameter(), t);
        assertEquals("Integer", ((Type) concretization.getTypeArgument()).getName());

        assertEquals(1, classE.getIncomingTypings().size());

        Method m = detect(model, Method.class, "m");
        assertEquals(1, m.getIncomingInvocations().size());
        assertEquals(classE, m.getParentType());
    }

    @Test
    void testParametricInheritance() {
        ParametricClass classC = first(model, ParametricClass.class, "C");
        assertNotNull(classC);
        Collection<TInheritance> inheritances = classC.getSubInheritances();
        assertEquals(2, inheritances.size());
        for (TInheritance inheritance : inheritances) {
            assertEquals(ParametricInheritance.class, inheritance.getClass());
            assertEquals(2, ((ParametricInheritance) inheritance).getConcretizations().size());
        }
    }

    @Test
    void testParametricImplementation() {
        ParametricInterface myInterface = first(model, ParametricInterface.class, "MyInterface");
        assertNotNull(myInterface);
        Collection<TImplementation> implementations = myInterface.getImplementations();
        assertEquals(1, implementations.size());
        TImplementation impl = firstOf(implementations);
        assertEquals(ParametricImplementation.class, impl.getClass());
        assertEquals(1, ((ParametricImplementation) impl).getConcretizations().size());
    }

    @Test
    void testStringComparableImplementation() {
        Class implementingClass = detect(model, Class.class, "ClassWithStringComparable");
        assertNotNull(implementingClass);

        TImplementation implementation = firstOf(implementingClass.getInterfaceImplementations());
        assertSame(ParametricImplementation.class, implementation.getClass());
        assertEquals("Comparable", ((TNamedEntity) implementation.getMyInterface()).getName());
        assertEquals("String", ((TNamedEntity) firstOf(((ParametricImplementation) implementation)
                .getConcretizations()).getTypeArgument()).getName());
    }

    @Test
    void testParametricInvocation() {
        ParametricMethod parametricMethod = first(model, ParametricMethod.class, "parametricMethod");
        assertNotNull(parametricMethod);
        Collection<TInvocation> invocations = parametricMethod.getIncomingInvocations();
        assertEquals(1, invocations.size());
        TInvocation invocation = firstOf(invocations);
        assertEquals(ParametricInvocation.class, invocation.getClass());
        assertEquals(1, ((ParametricInvocation) invocation).getConcretizations().size());
    }

    @Test
    void testTypeParameterAsConcreteType() {
        ParametricClass classB = first(model, ParametricClass.class, "B");
        assertNotNull(classB);
        ParametricClass classC = first(model, ParametricClass.class, "C");
        assertNotNull(classC);
        ParametricClass classD = first(model, ParametricClass.class, "D");
        assertNotNull(classD);

        assertEquals(2, classC.getSubInheritances().size());
        assertEquals(firstOf(classB.getSuperInheritances()).getSuperclass(), classC);
        assertEquals(firstOf(classD.getSuperInheritances()).getSuperclass(), classC);

        for (TInheritance inheritance : classC.getSubInheritances()) {
            assertEquals(ParametricInheritance.class, inheritance.getClass());
            ParametricInheritance parametricInheritance = (ParametricInheritance) inheritance;

            assertEquals(2, parametricInheritance.getConcretizations().size());
            Iterator<TConcretization> iterator = parametricInheritance.getConcretizations().iterator();

            TConcretization concretizationToTypeParameter = iterator.next();
            assertEquals(TypeParameter.class, concretizationToTypeParameter.getTypeArgument().getClass());
            assertEquals(inheritance.getSubclass(),
                    ((TypeParameter) concretizationToTypeParameter.getTypeArgument()).getTypeContainer());
            assertEquals(TypeParameter.class, concretizationToTypeParameter.getTypeParameter().getClass());
            assertEquals(inheritance.getSuperclass(),
                    ((TypeParameter) concretizationToTypeParameter.getTypeParameter()).getTypeContainer());

            TConcretization concretizationToClass = iterator.next();
            assertEquals(Class.class, concretizationToClass.getTypeArgument().getClass());
            assertEquals(TypeParameter.class, concretizationToClass.getTypeParameter().getClass());
            assertEquals(inheritance.getSuperclass(),
                    ((TypeParameter) concretizationToClass.getTypeParameter()).getTypeContainer());
        }
    }

    @Test
    void testParametericClass() {
        ParametricClass generic = named(model, ParametricClass.class, "Dictionary").stream()
                .filter(c -> !isTrue(c.getIsStub()) && c.getTypeParameters().size() == 1
                        && ((TypeParameter) firstOf(c.getTypeParameters())).getName().equals("B")
                        && c.getAttributes().size() == 3)
                .findFirst().get();

        assertNotNull(generic);
        assertEquals("Dictionary", generic.getName());
        assertEquals(2, generic.getTypes().size()); // <B> , ImplicitVars
        for (TType t : generic.getTypes()) {
            String typName = ((TNamedEntity) t).getName();
            assertTrue(typName.equals("B") || typName.equals("ImplicitVars"));
        }

        assertEquals(1, generic.getTypeParameters().size());

        TypeParameter dicoParam = (TypeParameter) firstOf(generic.getTypeParameters());
        assertNotNull(dicoParam);
        assertEquals("B", dicoParam.getName());
        assertSame(generic, dicoParam.getTypeContainer());
    }

    @Test
    void testParametricConstructor() {
        Method getx = detect(model, Method.class, "getX");
        assertNotNull(getx);

        assertEquals(1, getx.getOutgoingInvocations().size());
        // VerveineJ expected a ParametricInvocation with 1 Concretization for `new ArrayList<ABC>()`; the constructor
        // is not generic, so the Invocation is plain (README, generics: the constructor of `new Box<Integer>()` is a
        // plain Invocation; the Concretization is on the ParametricReference)
        assertSame(Invocation.class, firstOf(getx.getOutgoingInvocations()).getClass());
        Invocation invocation = (Invocation) firstOf(getx.getOutgoingInvocations());

        Method constructor = (Method) firstOf(invocation.getCandidates());

        ParametricClass arrayList = (ParametricClass) constructor.getParentType();
        assertNotNull(arrayList);
        assertEquals("ArrayList", arrayList.getName());
        assertEquals(1, arrayList.getTypeParameters().size());

        ParametricReference reference = (ParametricReference) getx.getOutgoingReferences().stream()
                .filter(r -> r.getReferredEntity() == arrayList).findFirst().get();
        assertEquals(1, reference.getConcretizations().size());

        Concretization concretization = (Concretization) firstOf(reference.getConcretizations());
        assertSame(firstOf(arrayList.getTypeParameters()), concretization.getTypeParameter());
    }

    @Test
    void testTypeParameterAsType() {
        Method gebb = detect(model, Method.class, "getEntityByBinding");
        assertNotNull(gebb);
        assertEquals(1, gebb.getParameters().size());
        Parameter bnd = (Parameter) firstOf(gebb.getParameters());
        assertNotNull(bnd);
        assertEquals("bnd", bnd.getName());

        Type b = (Type) bnd.getDeclaredType();
        assertNotNull(b);
        assertEquals("B", b.getName());
        assertSame(TypeParameter.class, b.getClass());

        ContainerEntity cont = (ContainerEntity) b.getTypeContainer();
        assertNotNull(cont);
        assertEquals("Dictionary", cont.getName());
        assertSame(ParametricClass.class, cont.getClass());
    }

    @Test
    void testMethodParameterTypes() {
        ParametricMethod meth = detect(model, ParametricMethod.class, "ensureFamixEntity");
        assertEquals(3, meth.getParameters().size());

        for (TParameter tparam : meth.getParameters()) {
            Parameter param = (Parameter) tparam;
            if (param.getName().equals("fmxClass")) {
                Type classT = (Type) param.getDeclaredType();
                assertNotNull(classT);
                assertEquals("Class", classT.getName());
                assertEquals(ParametricClass.class, classT.getClass());
                assertEquals(1, ((ParametricClass) classT).getTypeParameters().size());
                TypeParameter genericT = (TypeParameter) firstOf(((ParametricClass) classT).getTypeParameters());
                assertEquals("T", genericT.getName());
                assertSame(classT, genericT.getTypeContainer());
                TypeParameter concreteT = (TypeParameter) firstOf(((ParametricEntityTyping) param.getTyping()).getConcretizations()).getTypeArgument();
                assertEquals("T", concreteT.getName());
                assertSame(meth, concreteT.getTypeContainer());
            } else if (param.getName().equals("bnd")) {
                Type b = (Type) param.getDeclaredType();
                assertNotNull(b);
                assertEquals("B", b.getName());
                assertEquals(TypeParameter.class, b.getClass());
                assertSame(meth.getParentType(), b.getTypeContainer()); // B is defined in Dictionary class just as the method
            } else {
                assertEquals("name", param.getName());
            }
        }
    }

    @Test
    void testTypeParameterInMethodParameter() {
        Method meth = detect(model, Method.class, "parameterClass");
        assertNotNull(meth);

        assertEquals(1, meth.getParameters().size());
        Parameter param = (Parameter) firstOf(meth.getParameters());

        Type arrayList = (Type) param.getDeclaredType();
        assertNotNull(arrayList);
        assertEquals("ArrayList", arrayList.getName());
        assertEquals(ParametricClass.class, arrayList.getClass());
        assertEquals(1, ((ParametricClass) arrayList).getTypeParameters().size());

        Concretization concretization = (Concretization) firstOf(((ParametricEntityTyping) param.getTyping()).getConcretizations());
        TTypeArgument b = concretization.getTypeArgument();
        assertSame(TypeParameter.class, b.getClass());
        assertEquals("B", ((TypeParameter) b).getName());
        assertSame(meth.getParentType(), ((TypeParameter) b).getTypeContainer());
    }

    @Test
    void testIteratorIsParametricInterface() {
        ParametricInterface interface1 = detect(model, ParametricInterface.class, "Iterator");
        assertNotNull(interface1);
    }

    @Test
    void testImplementationOfParametricInterface() {
        Class classA = detect(model, Class.class, "ClassA");
        assertNotNull(classA);

        assertEquals(1, classA.getInterfaceImplementations().size());
        TImplementable myInterface = firstOf(classA.getInterfaceImplementations()).getMyInterface();
        assertEquals(ParametricInterface.class, myInterface.getClass());
        TImplementation implementation = firstOf(classA.getInterfaceImplementations());
        assertSame(ParametricImplementation.class, implementation.getClass());
        assertEquals(1, ((ParametricImplementation) implementation).getConcretizations().size());

        Concretization concretization = (Concretization) firstOf(((ParametricImplementation) implementation).getConcretizations());
        assertSame(firstOf(((ParametricInterface) myInterface).getTypeParameters()), concretization.getTypeParameter());
    }

    @Test
    void testTypeParameterInheritances() {
        ParametricClass genericWithInterfaceType = detect(model, ParametricClass.class, "GenericWithInterfaceType");
        assertNotNull(genericWithInterfaceType);
        ParametricClass genericWithMultipleInterfaceType = detect(model, ParametricClass.class, "GenericWithMultipleInterfaceType");
        assertNotNull(genericWithMultipleInterfaceType);

        TypeParameter t = (TypeParameter) firstOf(genericWithInterfaceType.getTypeParameters());
        assertNotNull(t);
        assertNotNull(t.getUpperBound());
        assertEquals("Animal", ((Type) t.getUpperBound()).getName());

        TypeParameter b = (TypeParameter) firstOf(genericWithMultipleInterfaceType.getTypeParameters());
        assertNotNull(b);
        assertNotNull(b.getUpperBound());
        // VerveineJ's test says all the bounds should be there (String, Animal, Interface2) once the metamodel can: it
        // has one upperBound, the first written (README, generics, TypeParameter)
        assertEquals("String", ((Type) b.getUpperBound()).getName());
    }

    @Test
    void testParametricReference() {
        ParametricClass resource = detect(model, ParametricClass.class, "Resource");
        assertNotNull(resource);
        // VerveineJ expected 1 ParametricReference, for the cast `(Resource<String>) r`: a cast is not a Reference
        // (README, behavioural associations); the return type `Resource<String>` is a ParametricEntityTyping
        assertEquals(0, resource.getIncomingReferences().size());
        assertEquals(1, resource.getIncomingTypings().size());
    }

    @Test
    void testSparqlListenerBug() {
        Method meth = detect(model, Method.class, "SparqlListener");
        assertNotNull(meth);
        assertEquals(3, meth.getOutgoingInvocations().size());
        for (TInvocation inv : meth.getOutgoingInvocations()) {
            // VerveineJ expected `copyOf(delegates)`; the signature is the one of the invoked method
            // (README, behavioural associations, Invocation)
            assertTrue(inv.getSignature().equals("isEmpty()")
                    || inv.getSignature().equals("emptyList()")
                    || inv.getSignature().equals("copyOf(Collection<? extends E>)"), inv.getSignature());
        }
    }
}
