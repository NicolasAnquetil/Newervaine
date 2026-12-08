package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.Collection;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_Annotations (#64), on resources/annotations with the two jars
 * of resources/annotations/lib on the classpath. The value of an AnnotationInstanceAttribute is the source text as
 * written (README, annotations and comments).
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJAnnotationsTest {

    private final FamixModel model = parse("annotations",
            "annotations/lib/jboss-interceptors-api_1.1_spec-1.0.1.Final-redhat-2.jar",
            "annotations/lib/stripes-1.5.5.jar");

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

    @Test
    void testAnnotationSubClass() {
        Class cl = detect(model, Class.class, "SubAnnotation");
        assertNotNull(cl);

        AnnotationType getProp = detect(model, AnnotationType.class, "GetProperty");
        assertEquals(getProp, cl.getTypeContainer());
    }

    @Test
    void testClassAnnotation() {
        Class cl = detect(model, Class.class, "Serializer");
        assertEquals(1, cl.getAnnotationInstances().size());
        AnnotationInstance sw = (AnnotationInstance) firstOf(cl.getAnnotationInstances());
        assertNotNull(sw);
        assertEquals("SuppressWarnings", ((TNamedEntity) sw.getAnnotationType()).getName());
        assertSame(sw.getAnnotatedEntity(), cl);
        assertEquals(1, sw.getAttributes().size());
        AnnotationInstanceAttribute swVal = (AnnotationInstanceAttribute) firstOf(sw.getAttributes());
        assertNotNull(swVal);
        assertEquals("value", ((TNamedEntity) swVal.getAnnotationTypeAttribute()).getName());
        assertEquals("\"serial\"", swVal.getValue());
    }

    @Test
    void testAnnotationOnInterface() {
        Interface service = detect(model, Interface.class, "IUniteService");
        assertNotNull(service);
        assertEquals(1, service.getAnnotationInstances().size());
        AnnotationInstance annotation = (AnnotationInstance) firstOf(service.getAnnotationInstances());
        assertEquals("RemoteServiceRelativePath", ((TNamedEntity) annotation.getAnnotationType()).getName());
    }

    @Test
    void testMethodAnnotation() {
        Class book = detect(model, Class.class, "Book");
        Collection<TMethod> bookMethods = book.getMethods();
        AnnotationType getProp = detect(model, AnnotationType.class, "GetProperty");
        assertNotNull(getProp);
        AnnotationTypeAttribute getAtt = (AnnotationTypeAttribute) firstOf(getProp.getAttributes());

        // 2 constructors, 4 getters, 4 setters, toString and the `<Initializer>` of DESIGN_PATTERNS
        assertEquals(12, bookMethods.size());
        for (TMethod tmeth : bookMethods) {
            Method meth = (Method) tmeth;
            Collection<TAnnotationInstance> annInstances = meth.getAnnotationInstances();
            if (meth.getName().startsWith("get")) {
                assertEquals(1, annInstances.size());
                AnnotationInstance annInst = (AnnotationInstance) firstOf(annInstances);
                assertSame(getProp, annInst.getAnnotationType());
                assertEquals(1, annInst.getAttributes().size());
                AnnotationInstanceAttribute getValInst = (AnnotationInstanceAttribute) firstOf(annInst.getAttributes());
                assertSame(getAtt, getValInst.getAnnotationTypeAttribute());
            } else if (meth.getName().startsWith("set")) {
                assertEquals(1, annInstances.size());
                AnnotationInstance annInst = (AnnotationInstance) firstOf(annInstances);
                assertEquals("SetProperty", ((TNamedEntity) annInst.getAnnotationType()).getName());
            } else {
                assertEquals(0, annInstances.size());
            }
        }
    }

    @Test
    void testAttributeAnnotation() {
        Class book = detect(model, Class.class, "Book");
        Collection<TAttribute> bookAttributes = book.getAttributes();
        assertEquals(6, bookAttributes.size());
        for (TAttribute att : bookAttributes) {
            if (((TNamedEntity) att).getName().equals("time")) {
                assertEquals(1, ((Attribute) att).getAnnotationInstances().size());
            } else {
                assertEquals(0, ((Attribute) att).getAnnotationInstances().size());
            }
        }
    }

    @Test
    void testAnnotParamIsClass() {
        Attribute att = detect(model, Attribute.class, "time");
        assertNotNull(att);

        assertEquals(1, att.getAnnotationInstances().size());
        AnnotationInstance ann = (AnnotationInstance) firstOf(att.getAnnotationInstances());
        assertNotNull(ann);
        assertEquals("XmlElement", ((TNamedEntity) ann.getAnnotationType()).getName());
        assertSame(ann.getAnnotatedEntity(), att);
        assertEquals(3, ann.getAttributes().size());

        for (TAnnotationInstanceAttribute tannAtt : ann.getAttributes()) {
            AnnotationInstanceAttribute annAtt = (AnnotationInstanceAttribute) tannAtt;
            String name = ((TNamedEntity) annAtt.getAnnotationTypeAttribute()).getName();
            if (name.equals("type")) {
                assertEquals("String.class", annAtt.getValue());
            } else {
                assertTrue(name.equals("name") || name.equals("required"));
            }
        }
    }

    @Test
    void testAnnotationTypeFileAnchor() {
        AnnotationType xmle = detect(model, AnnotationType.class, "XmlElement");
        assertNotNull(xmle);
        assertNotNull(xmle.getSourceAnchor());
        assertEquals(IndexedFileAnchor.class, xmle.getSourceAnchor().getClass());
        // relative to the project root (IndexedFileAnchor.md), VerveineJ: the path it was given
        assertEquals("annotations/XmlElement.java", ((IndexedFileAnchor) xmle.getSourceAnchor()).getFileName());
        assertEquals(62, ((IndexedFileAnchor) xmle.getSourceAnchor()).getStartPos());
        assertEquals(176, ((IndexedFileAnchor) xmle.getSourceAnchor()).getEndPos());

        AnnotationTypeAttribute req = null;
        for (TAnnotationInstanceAttribute taia : ((AnnotationInstance) firstOf(xmle.getInstances())).getAttributes()) {
            AnnotationInstanceAttribute aia = (AnnotationInstanceAttribute) taia;
            if (((TNamedEntity) aia.getAnnotationTypeAttribute()).getName().equals("required")) {
                req = (AnnotationTypeAttribute) aia.getAnnotationTypeAttribute();
            }
        }
        assertNotNull(req);
        assertNotNull(req.getSourceAnchor());
        assertEquals(IndexedFileAnchor.class, req.getSourceAnchor().getClass());
        assertEquals("annotations/XmlElement.java", ((IndexedFileAnchor) req.getSourceAnchor()).getFileName());
        assertEquals(120, ((IndexedFileAnchor) req.getSourceAnchor()).getStartPos());
        assertEquals(145, ((IndexedFileAnchor) req.getSourceAnchor()).getEndPos());
    }

    @Test
    void testAnnotationOnVar() {
        Parameter param = detect(model, Parameter.class, "annotatedParam");
        assertNotNull(param);

        assertEquals(1, param.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(param.getAnnotationInstances());
        assertNotNull(inst);
        assertEquals("SuppressWarnings", ((TNamedEntity) inst.getAnnotationType()).getName());
        assertSame(inst.getAnnotatedEntity(), param);
        AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) firstOf(inst.getAttributes());
        assertEquals("\"blah\"", att.getValue());
    }

    @Test
    void testAnnotationCollectionOfString() {
        Method meth = detect(model, Method.class, "setPassword");
        assertNotNull(meth);

        assertEquals(1, meth.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(meth.getAnnotationInstances());
        assertNotNull(inst);

        assertEquals(2, inst.getAttributes().size());

        for (TAnnotationInstanceAttribute tatt : inst.getAttributes()) {
            AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) tatt;
            String name = ((TNamedEntity) att.getAnnotationTypeAttribute()).getName();
            if (name.equals("on")) {
                // VerveineJ expected {"signon", "newAccount", "editAccount"}: the value is the source text as written,
                // the source has spaces inside the braces (README, annotations and comments: gap vs
                // AnnotationInstanceAttribute.md, moosetechnology/Famix#1163)
                assertEquals("{ \"signon\", \"newAccount\", \"editAccount\" }", att.getValue());
            } else if (name.equals("required")) {
                assertEquals("true", att.getValue());
            } else {
                fail("We are in an attribute that does not exist");
            }
        }
    }

    @Test
    void testAnnotationType() {
        AnnotationType getProp = detect(model, AnnotationType.class, "GetProperty");
        assertNotNull(getProp);
        assertFalse(isTrue(getProp.getIsStub()));

        assertEquals(1, getProp.getAttributes().size());
        AnnotationTypeAttribute getAtt = (AnnotationTypeAttribute) firstOf(getProp.getAttributes());
        assertEquals("value", getAtt.getName());
        assertEquals(4, getProp.getInstances().size());

        AnnotationType annTyp = detect(model, AnnotationType.class, "InterceptorsOnInterceptor");
        assertNotNull(annTyp);
        assertFalse(isTrue(annTyp.getIsStub()));
        assertEquals(1, annTyp.getAttributes().size());
        assertEquals("value", ((TNamedEntity) firstOf(annTyp.getAttributes())).getName());
        assertEquals(2, annTyp.getInstances().size());

        annTyp = detect(model, AnnotationType.class, "Interceptors");
        assertNotNull(annTyp);
        assertTrue(annTyp.getIsStub());
        assertEquals(1, annTyp.getAttributes().size());
        assertEquals("value", ((TNamedEntity) firstOf(annTyp.getAttributes())).getName());
        assertEquals(3, annTyp.getInstances().size());
    }

    @Test
    void testAnnotationInstanceAttribute() {
        Class clss = detect(model, Class.class, "AnnotatedClass");
        assertNotNull(clss);

        assertEquals(1, clss.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(clss.getAnnotationInstances());
        assertEquals("Interceptors", ((TNamedEntity) inst.getAnnotationType()).getName());
        assertSame(inst.getAnnotatedEntity(), clss);

        assertEquals(1, inst.getAttributes().size());
        AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) firstOf(inst.getAttributes());
        assertNotNull(att);
        assertEquals("value", ((TNamedEntity) att.getAnnotationTypeAttribute()).getName());

        assertEquals("FirstInterceptorClass.class", att.getValue());
    }

    @Test
    void testAnnotationInstanceArrayOfOne() {
        Class clss = detect(model, Class.class, "AThirdAnnotatedClass");
        assertNotNull(clss);

        assertEquals(1, clss.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(clss.getAnnotationInstances());
        assertNotNull(inst);
        assertEquals("Interceptors", ((TNamedEntity) inst.getAnnotationType()).getName());
        assertSame(inst.getAnnotatedEntity(), clss);

        assertEquals(1, inst.getAttributes().size());
        AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) firstOf(inst.getAttributes());
        assertNotNull(att);
        assertEquals("value", ((TNamedEntity) att.getAnnotationTypeAttribute()).getName());

        // VerveineJ expected FirstInterceptorClass.class, without the braces of the array of one element; the value is
        // the source text as written (README, annotations and comments: gap vs
        // AnnotationInstanceAttribute.md, moosetechnology/Famix#1163)
        assertEquals("{FirstInterceptorClass.class}", att.getValue());
    }

    @Test
    void testAnnotationInstanceEmptyArrayForValue() {
        Class clss = detect(model, Class.class, "AnotherInterceptorClass");
        assertNotNull(clss);

        assertEquals(1, clss.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(clss.getAnnotationInstances());
        assertNotNull(inst);

        assertEquals(1, inst.getAttributes().size());
        AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) firstOf(inst.getAttributes());
        assertNotNull(att);
        assertEquals("{}", att.getValue());
    }

    @Test
    void testAnnotationInstanceArray() {
        Class clss = detect(model, Class.class, "AnotherAnnotatedClass");
        assertNotNull(clss);

        assertEquals(1, clss.getAnnotationInstances().size());
        AnnotationInstance inst = (AnnotationInstance) firstOf(clss.getAnnotationInstances());
        assertNotNull(inst);
        assertEquals("Interceptors", ((TNamedEntity) inst.getAnnotationType()).getName());
        assertSame(inst.getAnnotatedEntity(), clss);

        assertEquals(1, inst.getAttributes().size());
        AnnotationInstanceAttribute att = (AnnotationInstanceAttribute) firstOf(inst.getAttributes());
        assertNotNull(att);
        assertEquals("value", ((TNamedEntity) att.getAnnotationTypeAttribute()).getName());

        assertEquals("{FirstInterceptorClass.class, AnotherInterceptorClass.class}", att.getValue());
    }

    @Test
    void testAnnotationInstanceEnumValue() {
        Class clss = detect(model, Class.class, "AnnotatedWithEnumValue");
        AnnotationInstance instance = (AnnotationInstance) firstOf(clss.getAnnotationInstances());
        AnnotationInstanceAttribute attribute = (AnnotationInstanceAttribute) firstOf(instance.getAttributes());

        assertEquals("Propagation.SUPPORTS", attribute.getValue());
    }
}
