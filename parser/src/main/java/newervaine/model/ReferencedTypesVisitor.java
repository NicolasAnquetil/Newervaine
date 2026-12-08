package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.CatchClause;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.IPackageBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.ImportDeclaration;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.Name;
import org.eclipse.jdt.core.dom.PrimitiveType;
import org.eclipse.jdt.core.dom.QualifiedName;
import org.eclipse.jdt.core.dom.QualifiedType;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.SuperConstructorInvocation;
import org.eclipse.jdt.core.dom.SimpleType;
import org.eclipse.jdt.core.dom.SingleVariableDeclaration;
import org.eclipse.jdt.core.dom.StructuralPropertyDescriptor;
import org.eclipse.jdt.core.dom.ThrowStatement;
import org.eclipse.jdt.core.dom.TypeDeclaration;
import org.eclipse.jdt.core.dom.UnionType;

import java.util.ArrayList;
import java.util.List;

/**
 * Purpose: finds the types referenced by the code of a compilation unit, so that each has its entity (the
 * library ones as stubs). A type is referenced by any name that resolves to it (type names, imports,
 * annotations, {@code throws}, {@code new}, casts...), by the type of a variable, field or method name it
 * resolves (declared type, return type, parameter types, declaring type), by a primitive type keyword
 * (including {@code void}), and by the implicit superclass of a declared class.
 * Collaborators: {@link TypeResolver} and {@link MemberResolver} (do the work for each binding), {@link ModelBuilder} runs it on each unit.
 * It also creates the stubs of the methods, constructors and fields of library types that the code uses (calls,
 * field accesses, method references, {@code new X(...)}, {@code super(...)}), through {@link MemberResolver}.
 * Invariants: it creates entities only, no association; a type that does not resolve gets a stub named from
 * the source (matching import or qualified name written) with the kind its use implies (the first use decides); the return type of a constructor is not a reference.
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class ReferencedTypesVisitor extends ASTVisitor {

    private final TypeResolver types;
    private final MemberResolver members;
    private final List<ImportDeclaration> imports = new ArrayList<>();

    ReferencedTypesVisitor(TypeResolver types, MemberResolver members) {
        this.types = types;
        this.members = members;
    }

    @Override
    public boolean visit(SimpleName name) {
        IBinding binding = name.resolveBinding();
        if (binding instanceof ITypeBinding type && type.isRecovered()) {
            types.unresolved(writtenName(name), useOf(name));
        } else if (binding instanceof ITypeBinding type) {
            types.reference(type);
        } else if (binding instanceof IVariableBinding variable) {
            reference(variable);
        } else if (binding instanceof IMethodBinding method) {
            reference(method);
        }
        return false;
    }

    /** A qualified name that does not resolve to a type is named whole: the JDT binding of its parts is unreliable. */
    @Override
    public boolean visit(QualifiedName name) {
        IBinding binding = name.resolveBinding();
        if (binding instanceof ITypeBinding type && type.isRecovered()) {
            types.unresolved(name.getFullyQualifiedName(), useOf(name));
            return false;
        }
        return !(binding instanceof IPackageBinding);
    }

    /** Imports are handled last ({@link #endVisit(CompilationUnit)}): an import says nothing about the kind of a type. */
    @Override
    public boolean visit(ImportDeclaration node) {
        imports.add(node);
        return false;
    }

    @Override
    public void endVisit(CompilationUnit unit) {
        for (ImportDeclaration node : imports) {
            referenceImportedType(node);
        }
    }

    /** The type an import names: the imported type, or for a static import of a member, its declaring type. */
    private void referenceImportedType(ImportDeclaration node) {
        Name typeName = node.isStatic() && !node.isOnDemand() ? ((QualifiedName) node.getName()).getQualifier() : node.getName();
        IBinding binding = typeName.resolveBinding();
        if (binding instanceof ITypeBinding type) { // not a package, for an on-demand import
            if (type.isRecovered()) {
                types.unresolved(typeName.getFullyQualifiedName(), TypeResolver.UseKind.CLASS);
            } else {
                types.reference(type);
            }
        }
    }

    /** The name of an unresolved type as the source gives it: the matching single-type import, else as written. */
    private static String writtenName(SimpleName name) {
        for (Object each : ((CompilationUnit) name.getRoot()).imports()) {
            ImportDeclaration imported = (ImportDeclaration) each;
            if (!imported.isStatic() && !imported.isOnDemand()
                    && ((QualifiedName) imported.getName()).getName().getIdentifier().equals(name.getIdentifier())
                    && name.getLocationInParent() != QualifiedName.NAME_PROPERTY) {
                return imported.getName().getFullyQualifiedName();
            }
        }
        return name.getIdentifier();
    }

    /** What the place where the name is used implies for the kind of the type (docs/traits/TCanBeStub.md). */
    private static TypeResolver.UseKind useOf(Name name) {
        ASTNode type = name.getParent();
        if (type instanceof SimpleType || type instanceof QualifiedType) {
            // the type may be one alternative of a multi-catch
            ASTNode use = type.getParent() instanceof UnionType ? type.getParent() : type;
            StructuralPropertyDescriptor where = use.getLocationInParent();
            ASTNode owner = use.getParent();
            if (where == TypeDeclaration.SUPER_INTERFACE_TYPES_PROPERTY
                    || where == EnumDeclaration.SUPER_INTERFACE_TYPES_PROPERTY) {
                return TypeResolver.UseKind.INTERFACE;
            }
            if (where == MethodDeclaration.THROWN_EXCEPTION_TYPES_PROPERTY
                    || (where == SingleVariableDeclaration.TYPE_PROPERTY && owner.getLocationInParent() == CatchClause.EXCEPTION_PROPERTY)
                    || (where == ClassInstanceCreation.TYPE_PROPERTY && owner.getLocationInParent() == ThrowStatement.EXPRESSION_PROPERTY)) {
                return TypeResolver.UseKind.EXCEPTION;
            }
        }
        return TypeResolver.UseKind.CLASS;
    }

    @Override
    public boolean visit(PrimitiveType type) {
        types.reference(type.resolveBinding());
        return false;
    }

    @Override
    public boolean visit(TypeDeclaration node) {
        referenceSuperclass(node);
        return true;
    }

    @Override
    public boolean visit(EnumDeclaration node) {
        referenceSuperclass(node);
        return true;
    }

    /** A record has no entity (decision on #19), nor what it contains: it is skipped ({@link TypeDeclarationVisitor} warns). */
    @Override
    public boolean visit(RecordDeclaration node) {
        return false;
    }

    @Override
    public boolean visit(AnonymousClassDeclaration node) {
        types.reference(node.resolveBinding().getSuperclass());
        return true;
    }

    /** The superclass of a class, written or implicit ({@code Object}, {@code java.lang.Enum}); none for an interface. */
    private void referenceSuperclass(AbstractTypeDeclaration node) {
        ITypeBinding superclass = node.resolveBinding().getSuperclass();
        if (superclass != null) { // designed value: interfaces and annotation types have no superclass
            types.reference(superclass);
        }
    }

    private void reference(IVariableBinding variable) {
        types.reference(variable.getType());
        if (variable.getDeclaringClass() != null) { // designed value: only fields have a declaring class
            types.reference(variable.getDeclaringClass());
            if (MemberResolver.hasStubMembers(variable.getDeclaringClass())) {
                members.variable(variable);
            }
        }
    }

    private void reference(IMethodBinding method) {
        IMethodBinding declaration = method.getMethodDeclaration();
        types.reference(declaration.getDeclaringClass());
        if (!declaration.isConstructor()) {
            types.reference(declaration.getReturnType());
        }
        for (ITypeBinding parameter : declaration.getParameterTypes()) {
            types.reference(parameter);
        }
        if (MemberResolver.hasStubMembers(declaration.getDeclaringClass())) {
            members.method(declaration);
        }
    }

    /** The constructor of a library class called by {@code new X(...)}; an anonymous class has its own constructor. */
    @Override
    public boolean visit(ClassInstanceCreation node) {
        IMethodBinding constructor = node.resolveConstructorBinding();
        if (constructor != null) { // designed value: null when the type is unresolved
            reference(constructor);
        }
        return true;
    }

    /** The constructor of a library superclass called by {@code super(...)}. */
    @Override
    public boolean visit(SuperConstructorInvocation node) {
        IMethodBinding constructor = node.resolveConstructorBinding();
        if (constructor != null) { // designed value: null when the superclass is unresolved
            reference(constructor);
        }
        return true;
    }
}
