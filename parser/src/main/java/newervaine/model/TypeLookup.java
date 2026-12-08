package newervaine.model;

import org.eclipse.jdt.core.dom.ITypeBinding;

import java.util.Collection;
import java.util.Map;

/**
 * Purpose: finds the types of given qualified names in the analysed sources and the classpath (JDK included), as the
 * compiler would, for the names JDT gave no binding (a type written in a body it did not resolve).
 * Collaborators: implemented by {@link newervaine.frontend.SourceParser}; used by {@link TypeResolver} when the stubs
 * of the unresolved types are created.
 * Main API: {@link #find(Collection)}: the binding of each name that exists, no entry for the others.
 */
@FunctionalInterface
public interface TypeLookup {

    Map<String, ITypeBinding> find(Collection<String> qualifiedNames);
}
