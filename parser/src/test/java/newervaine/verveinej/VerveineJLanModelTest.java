package newervaine.verveinej;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.Class;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.*;
import org.moosetechnology.model.famix.famixtraits.*;

import java.util.Collection;
import java.util.List;

import static newervaine.verveinej.VerveineJModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Purpose: tests ported from VerveineJ's VerveineJTest_LanModel (#64), on resources/LANModel. VerveineJ parses each
 * of the nine files separately and incrementally (`-i`), merging the models; here the whole project is parsed at once
 * (there is no incremental mode), which gives the same entities. The first six tests are the generic checks of
 * VerveineJ's test base class.
 * Collaborators: {@link VerveineJModel}.
 */
class VerveineJLanModelTest {

    private static FamixModel model;

    @BeforeAll
    static void parseLanModel() {
        model = parse("LANModel", "LANModel");
    }

    private static Class aClass(String name) {
        return detect(model, Class.class, name);
    }

    private static <T> T firstOf(Collection<T> collection) {
        return collection.iterator().next();
    }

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

        Class obj = aClass("Object");
        assertNotNull(obj);
        assertSame(javaLang, obj.getTypeContainer());
        assertEquals(0, obj.getSuperInheritances().size());

        Class str = aClass("String");
        assertNotNull(str);
        assertSame(javaLang, str.getTypeContainer());
    }

    @Test
    void testSystemClass() {
        Class system = aClass("System");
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
    void testSourceLanguage() {
        Collection<SourceLanguage> languages = all(model, SourceLanguage.class);
        assertEquals(1, languages.size());
        assertEquals(SourceLanguage.class, firstOf(languages).getClass());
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
        // VerveineJ expected, for the classes, the interfaces, the packages and the inheritances, what the JDK it ran on
        // gives for the library types the code uses (String, StringBuffer, PrintStream, System and all their superclasses
        // and interfaces: Serializable, Comparable<String>, CharSequence, Constable, ConstantDesc, Appendable...), plus
        // the 10 classes (FileServer, Node, AbstractDestinationAddress, WorkStation, XPrinter, Packet, PrintServer,
        // SingleDestinationAddress, OutputServer, _Anonymous(IPrinter)) and IPrinter. Here only the library types the code
        // refers to have a stub, not their supertypes (README, types and stubs; same as Inner.testNumberOfClass)
        assertEquals(10 + 5, all(model, Class.class).size()); // + the stubs Object, String, StringBuffer, PrintStream, System
        assertEquals(1, all(model, Interface.class).size()); // IPrinter
        assertEquals(3, all(model, PrimitiveType.class).size()); // int, boolean, void
        assertEquals(0, all(model, ParametricInterface.class).size()); // VerveineJ 1: Comparable, a supertype of String
        // the 10 classes and the stub classes have one Inheritance (to Object, but Object); no library interface subtyping
        assertEquals(10, all(model, Inheritance.class).size());
        assertEquals(2, all(model, Implementation.class).size()); // XPrinter and the anonymous class implement IPrinter
        assertEquals(2 + 4, all(model, Package.class).size()); // moose, lan, server, java, lang, io: VerveineJ 7, also java.lang.constant

        // VerveineJ expected 40 + 8 + 1: 40 declared, 7 stub methods (println(), println(String), print(String),
        // StringBuffer.append, Object.equals, String.equals, Object.toString), the <Initializer>, and one more, the stub
        // constructor of the anonymous class (testAnonymous); no such constructor here (README, behavioural associations:
        // `new I() { }` is no Invocation; no default constructor, Method.md, decision on #18)
        assertEquals(40 + 1 + 7, all(model, Method.class).size());
        assertEquals(10 + 1, all(model, Attribute.class).size()); // 10 + System.out
        assertEquals(26, all(model, Parameter.class).size());
        // VerveineJ expected 55: the 54 here and the invocation of the constructor of the anonymous class
        assertEquals(54, all(model, Invocation.class).size());

        // VerveineJ expected 45 = 17 accesses to the attributes + 9 to System.out + 18 `this` + 1 `super` (its comment),
        // and none to a parameter or a local variable (no -alllocals). Here every use of a parameter or a local variable
        // is an Access too (README, behavioural associations): 25 + 5 more. The code (not the comments) writes 19 `this`
        // and 2 `super`, so 47 with the 26 of the attributes, against VerveineJ's 19:
        // this: Node.java:23, 27, 31, 35; SingleDestinationAddress.java:16, 20, 28; WorkStation.java:22, 33;
        // Packet.java:18, 22, 26, 30, 34, 38; FileServer.java:28; PrintServer.java:28, 35, 53
        // super: WorkStation.java:51, FileServer.java:24
        List<Access> accesses = all(model, Access.class);
        assertEquals(17 + 9, accesses.stream().filter(a -> firstOf(a.getCandidates()) instanceof Attribute).count());
        assertEquals(19, accesses.stream().filter(a -> ((TNamedEntity) firstOf(a.getCandidates())).getName().equals("this")).count());
        assertEquals(2, accesses.stream().filter(a -> ((TNamedEntity) firstOf(a.getCandidates())).getName().equals("super")).count());
        assertEquals(25, accesses.stream().filter(a -> firstOf(a.getCandidates()) instanceof Parameter).count());
        assertEquals(5, accesses.stream().filter(a -> firstOf(a.getCandidates()) instanceof LocalVariable).count());
        assertEquals(77, accesses.size());
        // VerveineJ expected 0 LocalVariables without -alllocals (not applicable here): `forInner` and `i` of PrintServer
        // are always built (README, members and variables)
        assertEquals(2, all(model, LocalVariable.class).size());

        assertEquals(1, all(model, AnnotationType.class).size()); // Override
        assertEquals(2, all(model, AnnotationInstance.class).size()); // PrintServer.output, SingleDestinationAddress.isDestinationFor
        assertEquals(32, all(model, Comment.class).size());
        assertEquals(0, all(model, ParametricClass.class).size());
    }

    @Test
    void testClassProperties() {
        Package lan = detect(model, Package.class, "lan");
        assertNotNull(lan);
        assertEquals("lan", lan.getName());

        Class node = aClass("Node");
        assertNotNull(node);
        assertEquals("Node", node.getName());
        assertEquals(11, node.getMethods().size());
        assertEquals(2, node.getAttributes().size());
        assertSame(lan, node.getTypeContainer());

        Class single = aClass("SingleDestinationAddress");
        assertNotNull(single);
        assertEquals("SingleDestinationAddress", single.getName());
        assertEquals(5, single.getMethods().size());
        assertEquals(1, single.getAttributes().size());
        assertSame(lan, single.getTypeContainer());

        Class outputServer = aClass("OutputServer");
        assertNotNull(outputServer);
        assertEquals("OutputServer", outputServer.getName());
        assertEquals(4, outputServer.getMethods().size());
        for (TMethod method : outputServer.getMethods()) {
            String name = ((TNamedEntity) method).getName();
            assertTrue(name.equals("<Initializer>") || name.equals("accept") || name.equals("canOutput") || name.equals("output"),
                    "Unknown method name: " + name);
        }
        assertEquals(1, outputServer.getAttributes().size());

        Package server = detect(model, Package.class, "server");
        assertNotNull(server);
        assertEquals("server", server.getName());

        Interface printer = detect(model, Interface.class, "IPrinter");
        assertNotNull(printer);
        assertEquals("IPrinter", printer.getName());
        assertEquals(1, printer.getMethods().size());
        assertEquals(0, printer.getAttributes().size());
        assertSame(server, printer.getTypeContainer());

        Class xPrinter = aClass("XPrinter");
        assertNotNull(xPrinter);
        assertEquals("XPrinter", xPrinter.getName());
        assertEquals(2, xPrinter.getMethods().size());
        assertEquals(1, xPrinter.getAttributes().size());
        assertSame(aClass("PrintServer"), xPrinter.getTypeContainer());
    }

    @Test
    void testAnonymous() {
        Class anonymous = aClass("_Anonymous(IPrinter)");
        assertNotNull(anonymous);
        assertEquals("_Anonymous(IPrinter)", anonymous.getName());
        // VerveineJ expected 2: print and a stub constructor; an anonymous class has no constructor entity (README,
        // behavioural associations: `new I() { }` is no Invocation; G17, no default constructor)
        assertEquals(1, anonymous.getMethods().size());
        assertEquals(0, anonymous.getAttributes().size());
        assertSame(detect(model, Method.class, "PrintServer"), anonymous.getTypeContainer());

        Method print = (Method) firstOf(anonymous.getMethods().stream().filter(m -> !isTrue(((TCanBeStub) m).getIsStub())).toList());
        assertEquals("print", print.getName());
        assertEquals(1, print.getOutgoingReferences().size()); // System
        // VerveineJ expected 1 (out); here also the uses of the parameter `contents` and of the local `forInner`
        // (README, behavioural associations)
        assertEquals(1, print.getAccesses().stream().filter(a -> firstOf(a.getCandidates()) instanceof Attribute).count()); // out
        assertEquals(3, print.getAccesses().size());
        assertEquals(1, print.getOutgoingInvocations().size()); // println
    }

    @Test
    void testStubPackages() {
        Package java = detect(model, Package.class, "java");
        assertNotNull(java);
        assertTrue(java.getIsStub());
        Package io = detect(model, Package.class, "io");
        assertNotNull(io);
        assertTrue(io.getIsStub());
        Package lan = detect(model, Package.class, "lan");
        assertNotNull(lan);
        assertFalse(isTrue(lan.getIsStub()));
        assertNotNull(lan.getParentPackage());
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's EntityDictionary.ensureFamixClass")
    void testEntitiesWithoutKeyAreDuplicated() {
    }

    @Test
    @Disabled("not applicable: tests VerveineJ's EntityDictionary.ensureFamixPackageJavaLang and ensureFamixClassObject")
    void testNamedEntities() {
    }

    @Test
    void testInheritance() {
        Class printServer = aClass("PrintServer");
        assertNotNull(printServer);
        assertEquals(1, printServer.getSuperInheritances().size());
        Inheritance inheritance = (Inheritance) firstOf(printServer.getSuperInheritances());
        assertSame(printServer, inheritance.getSubclass());
        assertSame(aClass("OutputServer"), inheritance.getSuperclass());

        Class node = aClass("Node");
        assertEquals(1, node.getSuperInheritances().size());
        inheritance = (Inheritance) firstOf(node.getSuperInheritances());
        assertSame(node, inheritance.getSubclass());
        assertSame(aClass("Object"), inheritance.getSuperclass());

        // VerveineJ also checked the chain of `previous` / `next` between the Inheritance and the Implementation of
        // XPrinter; there is no `previous` / `next` here (README, structural associations)
        Class xPrinter = aClass("XPrinter");
        assertNotNull(xPrinter);
        assertEquals(1, xPrinter.getSuperInheritances().size()); // Object
        assertEquals(1, xPrinter.getInterfaceImplementations().size()); // IPrinter
        Implementation implementation = (Implementation) firstOf(xPrinter.getInterfaceImplementations());
        assertSame(xPrinter, implementation.getImplementingClass());
        assertSame(detect(model, Interface.class, "IPrinter"), implementation.getMyInterface());
        inheritance = (Inheritance) firstOf(xPrinter.getSuperInheritances());
        assertSame(xPrinter, inheritance.getSubclass());
        assertSame(aClass("Object"), inheritance.getSuperclass());

        Interface printer = detect(model, Interface.class, "IPrinter");
        assertEquals(0, printer.getSubInheritances().size());
        assertEquals(2, printer.getImplementations().size()); // XPrinter and the anonymous printer
    }

    @Test
    void testMethodProperties() {
        Method empty = detect(model, Method.class, "methodWithEmptyBody");
        assertNotNull(empty);
        assertEquals("methodWithEmptyBody", empty.getName());
        assertEquals("methodWithEmptyBody()", empty.getSignature());
        assertSame(aClass("Node"), empty.getParentType());
        assertSame(detect(model, PrimitiveType.class, "void"), empty.getDeclaredType());

        Method equalsMultiple = detect(model, Method.class, "equalsMultiple");
        assertNotNull(equalsMultiple);
        assertEquals("equalsMultiple", equalsMultiple.getName());
        assertEquals("equalsMultiple(AbstractDestinationAddress)", equalsMultiple.getSignature());
        assertSame(aClass("SingleDestinationAddress"), equalsMultiple.getParentType());
        assertSame(detect(model, PrimitiveType.class, "boolean"), equalsMultiple.getDeclaredType());

        Class fileServer = aClass("FileServer");
        assertNotNull(fileServer);
        Method name = null;
        for (TMethod method : fileServer.getMethods()) {
            if (((Method) method).getName().equals("name")) {
                name = (Method) method;
                break;
            }
        }
        assertNotNull(name);
        assertEquals("name", name.getName());
        assertEquals("name()", name.getSignature());
        assertSame(fileServer, name.getParentType());
        assertSame(aClass("String"), name.getDeclaredType());

        // constructors
        assertFalse(all(model, Initializer.class).isEmpty(), "No initializer found !");
        for (Initializer initializer : all(model, Initializer.class)) {
            // VerveineJ also checked that the Initializers named after their class are constructors: here a
            // constructor is a Method, never an Initializer (Method.md, decision on #18)
            assertFalse(isConstructor(initializer));
            assertEquals("<Initializer>", initializer.getName());
        }
        for (Method method : all(model, Method.class)) {
            if (!isTrue(method.getIsStub()) && isConstructor(method)) {
                assertFalse(isTrue(method.getIsInitializer()));
            }
        }
    }

    @Test
    void testFieldType() {
        Class node = aClass("Node");
        assertNotNull(node);
        assertEquals(2, node.getAttributes().size());
        for (TAttribute tAttribute : node.getAttributes()) {
            Attribute attribute = (Attribute) tAttribute;
            if (attribute.getName().equals("nextNode")) {
                assertSame(node, attribute.getParentType());
                assertSame(node, attribute.getDeclaredType());
            } else if (attribute.getName().equals("name")) {
                assertSame(node, attribute.getParentType());
                assertSame(aClass("String"), attribute.getDeclaredType());
            } else {
                fail("Unknown attribute: " + attribute.getName());
            }
        }
    }

    @Test
    void testStubs() {
        // the stub "lang" package, "Object" and "String" inside it
        Package lang = detect(model, Package.class, "lang");
        assertNotNull(lang);
        assertTrue(lang.getIsStub());

        Class object = aClass("Object");
        assertNotNull(object);
        assertTrue(object.getIsStub());
        assertSame(lang, object.getTypeContainer());

        Class string = aClass("String");
        assertNotNull(string);
        assertTrue(string.getIsStub());
        assertSame(lang, string.getTypeContainer());

        Class node = aClass("Node");
        assertNotNull(node);
        assertFalse(isTrue(node.getIsStub()));

        Method initializer = detect(model, Method.class, "<Initializer>");
        assertNotNull(initializer);
        assertFalse(isTrue(initializer.getIsStub()));
    }

    @Test
    void testParameter() {
        Class node = aClass("Node");
        assertNotNull(node);
        assertFalse(node.getMethods().isEmpty(), "No methods in Node class !");
        for (TMethod tMethod : node.getMethods()) {
            Method method = (Method) tMethod;
            String name = method.getName();
            if (name.equals("Node") || name.equals("methodWithEmptyBody") || name.equals("canOriginate") || name.equals("canOutput")) {
                assertEquals(0, method.getParameters().size(), "Wrong number of parameter for method Node." + name + "()");
            } else if (name.equals("name") || name.equals("nextNode")) {
                assertTrue(method.getParameters().size() == 0 || method.getParameters().size() == 1,
                        "Wrong number of parameter for method Node." + name + "()");
            } else if (name.equals("accept") || name.equals("send") || name.equals("printOn")) {
                assertEquals(1, method.getParameters().size(), "Wrong number of parameter for method Node." + name + "()");
            } else {
                fail("Unknown method name: " + name);
            }
        }

        Interface printer = detect(model, Interface.class, "IPrinter");
        assertNotNull(printer);
        Method print = (Method) firstOf(printer.getMethods());
        assertEquals(2, print.getParameters().size());
        for (TParameter tParameter : print.getParameters()) {
            Parameter parameter = (Parameter) tParameter;
            assertSame(print, parameter.getParentBehaviouralEntity());
            if (parameter.getName().equals("contents")) {
                assertSame(aClass("String"), parameter.getDeclaredType());
            } else if (parameter.getName().equals("rv")) {
                assertSame(detect(model, PrimitiveType.class, "boolean"), parameter.getDeclaredType());
            } else {
                fail("Unknown parameter name: " + parameter.getName());
            }
        }
    }

    @Test
    void testImplicitVar() {
        boolean testRan = false;
        Class single = aClass("SingleDestinationAddress");
        assertNotNull(single);
        for (TMethod tMethod : single.getMethods()) {
            Method method = (Method) tMethod;
            if (method.getName().equals("isDestinationFor")) {
                testRan = true;
                assertEquals(1, method.getOutgoingInvocations().size());
                Invocation invocation = (Invocation) firstOf(method.getOutgoingInvocations());
                assertEquals(ImplicitVariable.class, invocation.getReceiver().getClass());
                ImplicitVariable receiver = (ImplicitVariable) invocation.getReceiver();
                assertEquals("this", receiver.getName());
                assertSame(method, receiver.getParentBehaviouralEntity());
            }
        }
        assertTrue(testRan, "Method SingleDestinationAddress.isDestinationFor() not found");

        testRan = false;
        Class workStation = aClass("WorkStation");
        assertNotNull(workStation);
        for (TMethod tMethod : workStation.getMethods()) {
            Method method = (Method) tMethod;
            if (method.getName().equals("name")) {
                testRan = true;
                assertEquals(1, method.getOutgoingInvocations().size());
                Invocation invocation = (Invocation) firstOf(method.getOutgoingInvocations());
                assertEquals(ImplicitVariable.class, invocation.getReceiver().getClass());
                ImplicitVariable receiver = (ImplicitVariable) invocation.getReceiver();
                assertEquals("super", receiver.getName());
                assertSame(method, receiver.getParentBehaviouralEntity());
            }
        }
        assertTrue(testRan, "Method WorkStation.name() not found");
    }

    @Test
    void testInvocation() {
        Class node = aClass("Node");
        assertNotNull(node);
        assertFalse(node.getMethods().isEmpty(), "No method found in Node !");
        for (TMethod tMethod : node.getMethods()) {
            Method method = (Method) tMethod;
            String name = method.getName();
            if (name.equals("name") || name.equals("nextNode") || name.equals("methodWithEmptyBody")
                    || name.equals("canOutput") || name.equals("canOriginate")) {
                assertEquals(0, method.getOutgoingInvocations().size(), "Wrong number of outgoing invocation for Node." + method.getSignature());
            } else if (name.equals("Node") || name.equals("accept")) {
                assertEquals(1, method.getOutgoingInvocations().size(), "Wrong number of outgoing invocation for Node." + method.getSignature());
            } else if (name.equals("send")) {
                assertEquals(6, method.getOutgoingInvocations().size(), "Wrong number of outgoing invocation for Node.send()");
            } else if (name.equals("printOn")) {
                assertEquals(8, method.getOutgoingInvocations().size(), "Wrong number of outgoing invocation for Node.printOn()");
            } else {
                fail("Unknown method: " + name);
            }
        }

        // VerveineJ also checked the chain (`previous` / `next`) of the invocations of a method: there is no `previous` /
        // `next` here (README, structural associations: the examples do not write them), so it is not checked

        Class single = aClass("SingleDestinationAddress");
        assertNotNull(single);
        assertFalse(single.getMethods().isEmpty(), "No method found in SingleDestinationAddress !");
        for (TMethod tMethod : single.getMethods()) {
            for (TInvocation invocation : ((Method) tMethod).getOutgoingInvocations()) {
                assertEquals(1, invocation.getCandidates().size());
                Method invoked = (Method) firstOf(invocation.getCandidates());
                assertTrue(invoked.getSignature().equals("equalsSingle(String)") || invoked.getSignature().equals("id()")
                        || invoked.getSignature().equals("equals(Object)"),
                        "Unexpected invoked method signature: " + invoked.getSignature());
                if (invoked.getSignature().equals("equalsSingle(String)")) {
                    assertSame(single, ((Method) invocation.getSender()).getParentType());
                    assertEquals("this", ((TNamedEntity) invocation.getReceiver()).getName());
                    assertSame(detect(model, Method.class, "equalsSingle"), firstOf(invocation.getCandidates()));
                } else if (invoked.getSignature().equals("id()")) {
                    assertSame(detect(model, Method.class, "equalsSingle"), invocation.getSender());
                    // VerveineJ expected `this` as the receiver of the unqualified call `id()`; none here (README,
                    // behavioural associations, Invocation: no receiver for `m()`, `this` only when written)
                    assertNull(invocation.getReceiver());
                    assertSame(single, ((Method) firstOf(invocation.getCandidates())).getParentType());
                } else {
                    assertSame(detect(model, Method.class, "equalsSingle"), invocation.getSender());
                    assertNull(invocation.getReceiver());
                    assertSame(aClass("String"), ((Method) firstOf(invocation.getCandidates())).getParentType());
                }
            }
        }
    }

    @Test
    void testAccess() {
        Attribute name = detect(model, Attribute.class, "name");
        assertNotNull(name);
        assertEquals(2, name.getIncomingAccesses().size());
        for (TAccess access : name.getIncomingAccesses()) {
            Method accessor = (Method) access.getAccessor();
            assertEquals("name", accessor.getName());
            assertSame(Method.class, accessor.getClass());
            assertEquals("Node", ((TNamedEntity) accessor.getParentType()).getName());
            if (accessor.getSignature().equals("name()")) {
                assertTrue(isTrue(access.getIsRead()), "Wrong read/write property in access from " + accessor.getSignature());
                assertFalse(isTrue(access.getIsWrite()), "Wrong read/write property in access from " + accessor.getSignature());
            } else {
                assertFalse(isTrue(access.getIsRead()), "Wrong read/write property in access from " + accessor.getSignature());
                assertTrue(isTrue(access.getIsWrite()), "Wrong read/write property in access from " + accessor.getSignature());
            }
        }

        Attribute serverType = detect(model, Attribute.class, "serverType");
        assertNotNull(serverType);
        assertEquals(2, serverType.getIncomingAccesses().size());
        for (TAccess tAccess : serverType.getIncomingAccesses()) {
            Access access = (Access) tAccess;
            Method accessor = (Method) access.getAccessor();
            if (accessor.getName().equals("setServerType")) {
                assertSame(Method.class, accessor.getClass());
                assertEquals("FileServer", ((TNamedEntity) accessor.getParentType()).getName());
            } else {
                // VerveineJ's <Initializer> is a Method; here an Initializer, a subclass of Method (Initializer.md)
                assertSame(Initializer.class, accessor.getClass());
                assertEquals("<Initializer>", accessor.getName());
                assertEquals("OutputServer", ((TNamedEntity) accessor.getParentType()).getName());
            }
            assertFalse(isTrue(access.getIsRead()));
            assertTrue(isTrue(access.getIsWrite()));
        }

        Method output = null;
        for (Method method : named(model, Method.class, "output")) {
            if (((TNamedEntity) method.getParentType()).getName().equals("PrintServer")) {
                output = method;
                break;
            }
        }
        assertNotNull(output);
        int foundOut = 0;
        int foundSelf = 0;
        int foundPrinter = 0;
        int foundThePacket = 0; // VerveineJ's test commented it out: no Access to a parameter without -alllocals
        int foundI = 0; // a local variable: same
        for (TAccess access : output.getAccesses()) {
            assertEquals(output, access.getAccessor());
            switch (((TNamedEntity) firstOf(access.getCandidates())).getName()) {
                case "out" -> foundOut++;
                case "this" -> foundSelf++;
                case "printer" -> foundPrinter++;
                case "thePacket" -> foundThePacket++;
                case "i" -> foundI++;
                default -> fail("Unexpected field accessed: " + ((TNamedEntity) firstOf(access.getCandidates())).getName());
            }
            if (!((TNamedEntity) firstOf(access.getCandidates())).getName().equals("i")) {
                assertTrue(isTrue(access.getIsRead()));
                assertFalse(isTrue(access.getIsWrite()));
            }
        }
        assertEquals(1, foundThePacket);
        assertEquals(3, foundI); // `int i = 0` (a write, G40), `i < 80` and `i++`
        assertEquals(3, foundOut);
        assertEquals(1, foundSelf);
        assertEquals(1, foundPrinter);
    }

    private static void assertAnchor(TSourceEntity entity, String file, int start, int end) {
        SourceAnchor anchor = (SourceAnchor) entity.getSourceAnchor();
        assertNotNull(anchor);
        assertSame(entity, anchor.getElement());
        assertSame(IndexedFileAnchor.class, anchor.getClass());
        assertEquals(file, ((IndexedFileAnchor) anchor).getFileName());
        assertEquals(start, ((IndexedFileAnchor) anchor).getStartPos());
        assertEquals(end, ((IndexedFileAnchor) anchor).getEndPos());
    }

    @Test
    void testSourceAnchors() {
        // file names are relative to the project root (resources), not to the directory of the VerveineJ run
        assertAnchor(aClass("XPrinter"), "LANModel/moose/lan/server/PrintServer.java", 235, 528);
        // VerveineJ expected 64, the start of the Javadoc of Node; an anchor starts at the first modifier (docs/entities/IndexedFileAnchor.md)
        assertAnchor(aClass("Node"), "LANModel/moose/lan/Node.java", 122, 1281);
        assertAnchor(detect(model, Method.class, "equalsMultiple"), "LANModel/moose/lan/SingleDestinationAddress.java", 695, 782);
        // VerveineJ expected 230-239, the name `originator` only; a declaration is anchored from its first modifier to
        // the `;` (docs/entities/IndexedFileAnchor.md, README members and variables): `private Node originator;`
        assertAnchor(detect(model, Attribute.class, "originator"), "LANModel/moose/lan/Packet.java", 217, 240);
    }

    @Test
    void testModifiers() {
        Class outputServer = aClass("OutputServer");
        assertNotNull(outputServer);
        assertTrue(isTrue(outputServer.getIsAbstract()));
        assertEquals("public", outputServer.getVisibility());

        assertEquals(4, outputServer.getMethods().size());
        for (TMethod tMethod : outputServer.getMethods()) {
            Method method = (Method) tMethod;
            if (method.getName().equals("<Initializer>")) {
                // VerveineJ expected a private <Initializer>; it has no visibility here (README, members and variables)
                assertNull(method.getVisibility());
            } else {
                assertEquals("public", method.getVisibility());
            }
            assertNotEquals("protected", method.getVisibility());
            assertEquals(method.getName().equals("output"), isTrue(method.getIsAbstract()));
        }

        assertEquals(1, outputServer.getAttributes().size());
        Attribute attribute = (Attribute) firstOf(outputServer.getAttributes());
        assertEquals("protected", attribute.getVisibility());
    }

    @Test
    void testMetric() {
        Collection<Method> accepts = named(model, Method.class, "accept");
        assertEquals(3, accepts.size());
        for (Method method : accepts) {
            Class owner = (Class) method.getParentType();
            assertNotNull(owner);
            switch (owner.getName()) {
                case "OutputServer" -> {
                    assertEquals(2, method.getCyclomaticComplexity());
                    assertEquals(3, method.getNumberOfStatements());
                }
                case "Node" -> {
                    assertEquals(1, method.getCyclomaticComplexity());
                    assertEquals(1, method.getNumberOfStatements());
                }
                case "WorkStation" -> {
                    assertEquals(2, method.getCyclomaticComplexity());
                    assertEquals(4, method.getNumberOfStatements());
                }
                default -> fail("Unknown class name: " + owner.getName());
            }
        }
    }

    @Test
    void testAnnotation() {
        AnnotationType override = detect(model, AnnotationType.class, "Override");
        assertNotNull(override);
        assertEquals("Override", override.getName());

        assertAnnotatedOnly("PrintServer", "output", override);
        assertAnnotatedOnly("SingleDestinationAddress", "isDestinationFor", override);
    }

    private static void assertAnnotatedOnly(String className, String annotatedMethod, AnnotationType override) {
        Class clazz = aClass(className);
        assertNotNull(clazz);
        assertFalse(clazz.getMethods().isEmpty(), "No method found in " + className);
        for (TMethod tMethod : clazz.getMethods()) {
            Method method = (Method) tMethod;
            Collection<TAnnotationInstance> instances = method.getAnnotationInstances();
            if (method.getName().equals(annotatedMethod)) {
                assertEquals(1, instances.size());
                AnnotationInstance instance = (AnnotationInstance) firstOf(instances);
                assertEquals("Override", ((TNamedEntity) instance.getAnnotationType()).getName());
                assertSame(override, instance.getAnnotationType());
                assertSame(method, instance.getAnnotatedEntity());
            } else {
                assertEquals(0, instances.size());
            }
        }
    }
}
