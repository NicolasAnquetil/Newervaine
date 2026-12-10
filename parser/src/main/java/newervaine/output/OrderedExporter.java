package newervaine.output;

import ch.akuhn.fame.Repository;
import ch.akuhn.fame.fm3.MetaDescription;
import ch.akuhn.fame.fm3.PropertyDescription;
import ch.akuhn.fame.parser.ParseClient;

import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Purpose: exports a repository to a printer (a {@link ParseClient}) as Fame's {@code RepositoryVisitor} does
 * (FameJava d6ebd19), but in the order of {@code repository.getElements()}: the insertion order that
 * {@code OrderedRepository} keeps, which is also the order of the ids. Fame's own visitor walks a {@code HashSet} copy,
 * so its elements come out in identity-hash order; this one streams each element to the printer as it is visited,
 * nothing of the document is kept.
 * Collaborators: {@link JsonWriter} and {@link MseWriter} run it on Fame's JSON or MSE printer.
 * Invariants: the events are Fame's, element for element: the id of an element is its position in
 * {@code getElements()} from 1; its properties are the non-derived ones with a value, {@code name} first, then the
 * non-composite ones, then the composite ones, each group by name; a single boolean that is false is left out (Moose
 * reads it as false); a reference to an element outside the repository is reported on stderr and left out.
 * Main API: {@link #export(Repository, ParseClient)}.
 */
final class OrderedExporter {

    /** Fame's built-in meta-descriptions, never exported. */
    private static final Set<MetaDescription> BUILT_IN = Set.of(MetaDescription.OBJECT, MetaDescription.STRING,
            MetaDescription.NUMBER, MetaDescription.BOOLEAN, MetaDescription.DATE);

    /** Fame's order of the properties of an element. */
    private static final Comparator<PropertyDescription> PROPERTY_ORDER = Comparator
            .comparing((PropertyDescription property) -> !property.getName().equals("name"))
            .thenComparing(PropertyDescription::isComposite)
            .thenComparing(PropertyDescription::getName);

    private final Repository repository;
    private final ParseClient printer;
    private final Map<Object, Integer> ids = new IdentityHashMap<>();
    /** The exported properties of each meta-description, in {@link #PROPERTY_ORDER}. */
    private final Map<MetaDescription, List<PropertyDescription>> properties = new IdentityHashMap<>();

    private OrderedExporter(Repository repository, ParseClient printer) {
        this.repository = repository;
        this.printer = printer;
    }

    /** Prints the whole repository, then ends the document (Fame's printers close their stream there). */
    static void export(Repository repository, ParseClient printer) {
        new OrderedExporter(repository, printer).export();
    }

    @SuppressWarnings("unchecked")
    private void export() {
        Collection<Object> elements = repository.getElements();
        int id = 1;
        for (Object each : elements) {
            ids.put(each, id++);
        }
        printer.beginDocument();
        boolean first = true;
        for (Object each : elements) {
            if (each instanceof MetaDescription meta && BUILT_IN.contains(meta)) {
                continue;
            }
            if (!first) {
                printer.printEntitySeparator();
            }
            first = false;
            element(each);
        }
        printer.endDocument();
    }

    private void element(Object element) {
        MetaDescription meta = repository.descriptionOf(element);
        printer.beginElement(meta.getFullname());
        printer.serial(ids.get(element));
        for (PropertyDescription property : properties.computeIfAbsent(meta, OrderedExporter::exported)) {
            Collection<?> values = property.readAll(element);
            if (!values.isEmpty() && !isFalse(property, values)) {
                property(element, meta, property, values);
            }
        }
        printer.endElement(meta.getFullname());
    }

    private static List<PropertyDescription> exported(MetaDescription meta) {
        return meta.allProperties().stream().filter(property -> !property.isDerived()).sorted(PROPERTY_ORDER).toList();
    }

    /** True for a single boolean that is false: Fame leaves it out. */
    private static boolean isFalse(PropertyDescription property, Collection<?> values) {
        return property.getType() == MetaDescription.BOOLEAN && !property.isMultivalued()
                && !(Boolean) values.iterator().next();
    }

    private void property(Object element, MetaDescription meta, PropertyDescription property, Collection<?> values) {
        printer.printEntitySeparator();
        printer.beginAttribute(property.getName());
        if (property.isMultivalued()) {
            printer.beginMultivalue(property.getName());
        }
        boolean primitive = property.getType().isPrimitive();
        boolean root = property.getType().isRoot();
        Iterator<?> iterator = values.iterator();
        while (iterator.hasNext()) {
            value(element, meta, property, iterator.next(), primitive, root);
            if (iterator.hasNext()) {
                printer.printPropertySeparator();
            }
        }
        if (property.isMultivalued()) {
            printer.endMultivalue(property.getName());
        }
        printer.endAttribute(property.getName());
    }

    private void value(Object element, MetaDescription meta, PropertyDescription property, Object value,
            boolean primitive, boolean root) {
        if (value instanceof MetaDescription type && (type.isPrimitive() || type.isRoot())) {
            printer.reference(type.getName());
        } else if (primitive || root && (value instanceof String || value instanceof Boolean || value instanceof Number)) {
            printer.primitive(value);
        } else {
            Integer id = ids.get(value);
            if (id == null) { // designed value: Fame reports a reference to an element outside the repository and goes on
                System.err.println("** " + meta.getFullname() + " " + ids.get(element) + ": property "
                        + property.getName() + " refers to a " + value.getClass().getCanonicalName()
                        + " that is not in the repository: left out");
            } else {
                printer.reference(id);
            }
        }
    }
}
