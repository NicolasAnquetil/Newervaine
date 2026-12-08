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
 * Purpose: tests ported from VerveineJ's VerveineJTest_JWSBasic (#64), on resources/jws_basic/src with the
 * javax.jws API jar on the classpath; the first five are the generic checks of VerveineJ's test base class.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJJWSBasicTest {

    private final FamixModel model = parse("jws_basic/src", "jws_basic/lib/javax.jws-api-1.1.jar");

    @Test
    void testBelongsTo() {
        boolean found = false;
        for (Type type : all(model, Type.class)) {
            if (!isTrue(type.getIsStub())) {
                assertTrue(type.getTypeContainer() != null
                        || (type instanceof TPackageable packageable && packageable.getParentPackage() != null),
                        "a Type '" + type.getName() + "' does not belong to anything");
                found = true;
            }
        }
        assertTrue(found, "All Types are stubs");

        found = false;
        for (Method method : all(model, Method.class)) {
            if (!isTrue(method.getIsStub())) {
                assertNotNull(method.getParentType(), "a Method '" + method.getName() + "' does not belong to anything");
                found = true;
            }
        }
        assertTrue(found, "All BehaviouralEntities are stubs");

        found = false;
        for (Attribute attribute : all(model, Attribute.class)) {
            if (!isTrue(attribute.getIsStub())) {
                assertNotNull(attribute.getParentType(), "an Attribute '" + attribute.getName() + "' does not belong to anything");
                found = true;
            }
        }
        for (Parameter parameter : all(model, Parameter.class)) {
            if (!isTrue(parameter.getIsStub())) {
                assertNotNull(parameter.getParentBehaviouralEntity(), "a Parameter '" + parameter.getName() + "' does not belong to anything");
                found = true;
            }
        }
        for (LocalVariable local : all(model, LocalVariable.class)) {
            if (!isTrue(local.getIsStub())) {
                assertNotNull(local.getParentBehaviouralEntity(), "a LocalVariable '" + local.getName() + "' does not belong to anything");
                found = true;
            }
        }
        assertTrue(found, "All StructuralEntities are stubs");
    }

    @Test
    void testMethodAndClassSourceAnchor() {
        boolean found = false;
        for (Method m : all(model, Method.class)) {
            Type parent = (Type) m.getParentType();
            if (parent != null
                    && !(parent instanceof org.moosetechnology.model.famix.famixjavaentities.Enum)
                    && !m.getName().equals(parent.getName())
                    && !isTrue(m.getIsInitializer())
                    && parent.getSourceAnchor() != null) {
                assertNotNull(m.getSourceAnchor(),
                        "Method '" + m.getName() + "' has no SourceAnchor, whereas its parent '" + parent.getName() + "' has one");
                found = true;
            }
        }
        assertTrue(found, "No assertion was run");
    }

    @Test
    void testJavaCore() {
        Package java = detect(model, Package.class, "java");
        assertNotNull(java);

        Package javaLang = detect(model, Package.class, "lang");
        assertNotNull(javaLang);
        assertEquals(java, javaLang.getParentPackage());

        Class obj = detect(model, Class.class, "Object");
        assertNotNull(obj);
        assertSame(javaLang, obj.getTypeContainer());
        assertEquals(0, obj.getSuperInheritances().size());

        Class str = detect(model, Class.class, "String");
        assertNotNull(str);
        assertSame(javaLang, str.getTypeContainer());
    }

    @Test
    void testSystemClass() {
        Class system = detect(model, Class.class, "System");
        assertNotNull(system);
        Package javaLang = detect(model, Package.class, "lang");
        assertSame(javaLang, system.getTypeContainer());
        boolean found = false;
        for (TAttribute att : system.getAttributes()) {
            if (((TNamedEntity) att).getName().equals("out")) {
                found = true;
            } else {
                assertEquals("err", ((TNamedEntity) att).getName(), "Unexpected System attribute");
            }
        }
        assertTrue(found, "No out attribute in class System");
    }

    @Test
    void testPrimitiveTypes() {
        for (String name : new String[] {"byte", "short", "int", "long", "float", "double", "boolean", "char", "void"}) {
            for (NamedEntity entity : all(model, NamedEntity.class)) {
                if (name.equals(entity.getName())) {
                    assertEquals(PrimitiveType.class, entity.getClass());
                }
            }
        }
    }

    @Test
    void testEntitiesNumber() {
        // @WebService, @SOAPBinding, @WebMethod; JDT returns unresolved annotations: @Session, @WLHttpTransport
        // VerveineJ expected 3 + 2; `import javax.jws.WebResult;` (never used) also gives the stub WebResult: an
        // imported library type has a stub whether or not it is used (new README choice)
        assertEquals(3 + 2 + 1, all(model, AnnotationType.class).size());
    }

    private static void assertPackage(String name, String parentName, AnnotationType type) {
        Package container = (Package) type.getAnnotationTypesContainer();
        assertEquals(name, container.getName());
        assertEquals(parentName, ((Package) container.getParentPackage()).getName());
    }

    @Test
    void testAnnotation() {
        AnnotationType ann = detect(model, AnnotationType.class, "WebService");
        assertNotNull(ann);
        assertTrue(isTrue(ann.getIsStub()));
        assertEquals(3, ann.getInstances().size());

        assertEquals(3, ann.getAttributes().size());
        for (TAttribute ta : ann.getAttributes()) {
            assertEquals(AnnotationTypeAttribute.class, ta.getClass());
            String name = ((TNamedEntity) ta).getName();
            assertTrue(name.equals("name") || name.equals("serviceName") || name.equals("targetNamespace"));
        }

        Class cl = detect(model, Class.class, "SimpleBean");
        assertNotNull(cl);
        assertEquals(4, cl.getAnnotationInstances().size());
        for (TAnnotationInstance a : cl.getAnnotationInstances()) {
            AnnotationInstance ai = (AnnotationInstance) a;
            String name = ((TNamedEntity) ai.getAnnotationType()).getName();
            switch (name) {
                // packages are nested here (docs/entities/Package.md): jws is javax.jws, soap is javax.jws.soap
                // (weblogic.jws is another package named jws, so the package is checked by its parents)
                case "WebService" -> assertPackage("jws", "javax", ((AnnotationType) ai.getAnnotationType()));
                case "SOAPBinding" -> assertPackage("soap", "jws", ((AnnotationType) ai.getAnnotationType()));
                case "Session", "WLHttpTransport" -> { /* expected stubs */ }
                default -> fail("Unexpected AnnotationInstance for SimpleBean: " + name);
            }
        }

        Method rep = detect(model, Method.class, "orderResponse");
        assertNotNull(rep);
        assertEquals(1, rep.getAnnotationInstances().size());
        TAnnotationInstance annInst = rep.getAnnotationInstances().iterator().next();
        assertEquals("WebMethod", ((TNamedEntity) ((AnnotationInstance) annInst).getAnnotationType()).getName());
    }
}
