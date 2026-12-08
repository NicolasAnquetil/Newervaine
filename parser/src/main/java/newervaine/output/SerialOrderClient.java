package newervaine.output;

import ch.akuhn.fame.parser.ParseClient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Purpose: a {@link ParseClient} that makes Fame's export order deterministic. Fame's exporter walks the
 * elements through a {@code HashSet} (identity-hash order), so the elements come out in a different order from
 * run to run, although their serial numbers (ids) are stable (assigned in insertion order by
 * {@code OrderedRepository}). This client buffers the top-level elements and replays them to the real printer
 * sorted by serial number.
 * Collaborators: {@link JsonWriter} and {@link MseWriter} wrap Fame's JSON or MSE printer in it and call
 * {@code repository.accept(...)}.
 * Invariants: the events of one top-level element (between its {@code beginElement} and its {@code endElement},
 * nested ones included) are replayed unchanged and together; the separators between top-level elements are
 * dropped and emitted again between the sorted elements; the first {@code serial} of an element is its sort key.
 * Main API: the {@link ParseClient} methods.
 */
final class SerialOrderClient implements ParseClient {

    private static final class Element {
        int serial = -1;
        final List<Runnable> events = new ArrayList<>();
    }

    private final ParseClient printer;
    private final List<Element> elements = new ArrayList<>();
    private Element current;
    private int depth;

    SerialOrderClient(ParseClient printer) {
        this.printer = printer;
    }

    private void record(Runnable event) {
        current.events.add(event);
    }

    @Override
    public void beginDocument() {
        printer.beginDocument();
    }

    @Override
    public void endDocument() {
        elements.sort(Comparator.comparingInt(element -> element.serial));
        for (int i = 0; i < elements.size(); i++) {
            if (i > 0) {
                printer.printEntitySeparator();
            }
            elements.get(i).events.forEach(Runnable::run);
        }
        printer.endDocument();
    }

    @Override
    public void beginElement(String name) {
        if (depth == 0) {
            current = new Element();
            elements.add(current);
        }
        depth++;
        record(() -> printer.beginElement(name));
    }

    @Override
    public void endElement(String name) {
        depth--;
        record(() -> printer.endElement(name));
    }

    @Override
    public void serial(int serial) {
        if (current.serial < 0) {
            current.serial = serial;
        }
        record(() -> printer.serial(serial));
    }

    @Override
    public void printEntitySeparator() {
        if (depth > 0) {
            record(printer::printEntitySeparator);
        }
    }

    @Override
    public void beginAttribute(String name) {
        record(() -> printer.beginAttribute(name));
    }

    @Override
    public void endAttribute(String name) {
        record(() -> printer.endAttribute(name));
    }

    @Override
    public void beginMultivalue(String name) {
        record(() -> printer.beginMultivalue(name));
    }

    @Override
    public void endMultivalue(String name) {
        record(() -> printer.endMultivalue(name));
    }

    @Override
    public void printPropertySeparator() {
        record(printer::printPropertySeparator);
    }

    @Override
    public void directive(String name, String... values) {
        record(() -> printer.directive(name, values));
    }

    @Override
    public void primitive(Object value) {
        record(() -> printer.primitive(value));
    }

    @Override
    public void reference(int index) {
        record(() -> printer.reference(index));
    }

    @Override
    public void reference(String name) {
        record(() -> printer.reference(name));
    }

    @Override
    public void reference(String name, int index) {
        record(() -> printer.reference(name, index));
    }
}
