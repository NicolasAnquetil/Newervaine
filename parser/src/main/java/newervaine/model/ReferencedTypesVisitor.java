package newervaine.model;

import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.EnumDeclaration;
import org.eclipse.jdt.core.dom.IBinding;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IVariableBinding;
import org.eclipse.jdt.core.dom.PrimitiveType;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.TypeDeclaration;

/**
 * Purpose: finds the types referenced by the code of a compilation unit, so that each has its entity (the
 * library ones as stubs). A type is referenced by any name that resolves to it (type names, imports,
 * annotations, {@code throws}, {@code new}, casts...), by the type of a variable, field or method name it
 * resolves (declared type, return type, parameter types, declaring type), by a primitive type keyword
 * (including {@code void}), and by the implicit superclass of a declared class.
 * Collaborators: {@link TypeResolver} (does the work for each binding), {@link ModelBuilder} runs it on each unit.
 * Invariants: it creates entities only, no association; names that do not resolve (JDT reported the error)
 * are skipped; the return type of a constructor is not a reference.
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class ReferencedTypesVisitor extends ASTVisitor {

    private final TypeResolver types;

    ReferencedTypesVisitor(TypeResolver types) {
        this.types = types;
    }

    @Override
    public boolean visit(SimpleName name) {
        IBinding binding = name.resolveBinding();
        if (binding instanceof ITypeBinding type) {
            types.reference(type);
        } else if (binding instanceof IVariableBinding variable) {
            reference(variable);
        } else if (binding instanceof IMethodBinding method) {
            reference(method);
        }
        return false;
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

    @Override
    public boolean visit(RecordDeclaration node) {
        referenceSuperclass(node);
        return true;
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
    }
}
