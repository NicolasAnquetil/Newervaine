package newervaine.output;

import ch.akuhn.fame.internal.JSONPrinter;

/**
 * Purpose: Fame's {@link JSONPrinter} with valid JSON strings. Fame escapes only {@code "} and {@code \}, so a
 * newline, a tab or any other control character (below 0x20) of a value, such as the text of a multi-line
 * string value, would be written raw: invalid JSON. This printer escapes them too ({@code \n}, {@code \r}, {@code \t},
 * {@code \b}, {@code \f}, else a six-character escape with the code in hex).
 * Collaborators: {@link JsonWriter}.
 * Invariants: everything but the strings is printed by Fame, unchanged.
 * Main API: {@link #primitive(Object)}.
 */
final class StrictJsonPrinter extends JSONPrinter {

    StrictJsonPrinter(Appendable stream) {
        super(stream);
    }

    @Override
    public void primitive(Object value) {
        if (!(value instanceof String text)) {
            super.primitive(value);
            return;
        }
        append('"');
        for (char each : text.toCharArray()) {
            switch (each) {
                case '"' -> append("\\\"");
                case '\\' -> append("\\\\");
                case '\n' -> append("\\n");
                case '\r' -> append("\\r");
                case '\t' -> append("\\t");
                case '\b' -> append("\\b");
                case '\f' -> append("\\f");
                default -> {
                    if (each < 0x20) {
                        append(String.format("\\u%04x", (int) each));
                    } else {
                        append(each);
                    }
                }
            }
        }
        append('"');
    }
}
