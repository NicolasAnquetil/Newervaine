package newervaine.model;

import ch.akuhn.fame.MetaRepository;
import ch.akuhn.fame.Repository;

import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Purpose: a Fame {@link Repository} that exports its elements in insertion order. Fame keeps its elements
 * in a HashSet, ordered by identity hash code, so ids in the MSE/JSON output (assigned in iteration order)
 * would change from run to run.
 * Collaborators: {@link FamixModel} creates it; Fame's exporters read {@link #getElements()}.
 * Invariant: the elements are those of the superclass, in the order they were first added.
 * Main API: as {@link Repository}.
 */
final class OrderedRepository extends Repository {

    private final Collection<Object> inOrder = new LinkedHashSet<>();

    OrderedRepository(MetaRepository metamodel) {
        super(metamodel);
    }

    @Override
    public void add(Object element) {
        inOrder.add(element);
        super.add(element);
    }

    @Override
    public Collection getElements() {
        return inOrder;
    }
}
