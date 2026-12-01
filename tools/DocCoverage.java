import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Checks the pages of docs/entities and docs/traits against docs/metamodel.json.
 * Usage (repository root): java tools/DocCoverage.java [--missing] [docsDir]   (docsDir defaults to docs)
 * Errors (exit code 1): missing template sections, properties absent from a Properties table, table rows for
 * unknown properties or with a wrong type/multiplicity/opposite/flag, inherited properties not mentioned, broken links.
 * Not errors: missing pages (counted, listed with --missing) and links to pages not written yet ("pending").
 */
public class DocCoverage {

    static final List<String> ENTITY_SECTIONS = List.of("Purpose", "In Java", "Hierarchy", "Properties", "Inherited properties", "Open questions");
    static final List<String> TRAIT_SECTIONS = List.of("Purpose", "Used by", "Properties", "Open questions");
    static final List<String> COLUMNS = List.of("name", "type", "mult.", "opposite", "derived", "container");
    static final Pattern LINK = Pattern.compile("\\[[^\\]]*\\]\\(([^)\\s#]+)(?:#[^)]*)?\\)");
    static final Pattern CODE = Pattern.compile("`([^`]+)`");

    static final Set<String> errors = new TreeSet<>(), pending = new TreeSet<>(), missing = new TreeSet<>();

    public static void main(String[] args) throws IOException {
        List<String> params = new ArrayList<>(List.of(args));
        boolean listMissing = params.remove("--missing");
        Path docs = Path.of(params.isEmpty() ? "docs" : params.get(0));
        Map<?, ?> inventory = (Map<?, ?>) new Json(Files.readString(docs.resolve("metamodel.json"))).value();

        Map<String, Map<?, ?>> entities = byName(inventory.get("entities"), true);
        Map<String, Map<?, ?>> traits = byName(inventory.get("traits"), false);
        for (var e : entities.entrySet()) checkPage(docs.resolve("entities/" + e.getKey() + ".md"), e.getKey(), e.getValue(), true);
        for (var t : traits.entrySet()) checkPage(docs.resolve("traits/" + t.getKey() + ".md"), t.getKey(), t.getValue(), false);
        checkOrphans(docs, "entities", entities.keySet());
        checkOrphans(docs, "traits", traits.keySet());
        checkLinks(docs, entities.keySet(), traits.keySet());

        errors.forEach(e -> System.out.println("ERROR " + e));
        pending.forEach(p -> System.out.println("PENDING " + p));
        if (listMissing) missing.forEach(m -> System.out.println("MISSING " + m));
        System.out.printf("%d errors, %d pending links, %d missing pages%n", errors.size(), pending.size(), missing.size());
        if (!errors.isEmpty()) System.exit(1);
    }

    /** Entities, or the traits used by entities, by name. */
    static Map<String, Map<?, ?>> byName(Object list, boolean entities) {
        Map<String, Map<?, ?>> result = new TreeMap<>();
        for (Object o : (List<?>) list) {
            Map<?, ?> m = (Map<?, ?>) o;
            // page name = simple trait name (the used "famixjavaentities.TClassMetrics" is TClassMetrics.md)
            String name = (String) m.get("name");
            if (entities || (Boolean) m.get("usedByEntities")) result.put(name.substring(name.lastIndexOf('.') + 1), m);
        }
        return result;
    }

    static void checkOrphans(Path docs, String dir, Set<String> known) throws IOException {
        if (!Files.isDirectory(docs.resolve(dir))) return; // no pages written there yet
        try (var files = Files.list(docs.resolve(dir))) {
            for (Path f : files.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".md")).toList()) {
                String name = f.getFileName().toString().replace(".md", "");
                if (!known.contains(name)) errors.add(dir + "/" + name + ".md: no such entry in the inventory");
            }
        }
    }

    // ---- one page ----

    static void checkPage(Path page, String name, Map<?, ?> item, boolean entity) throws IOException {
        String label = (entity ? "entities/" : "traits/") + name + ".md";
        if (!Files.exists(page)) { missing.add(label); return; }
        List<String> lines = Files.readAllLines(page);
        Map<String, List<String>> sections = sections(lines);
        for (String s : entity ? ENTITY_SECTIONS : TRAIT_SECTIONS)
            if (!sections.containsKey(s)) errors.add(label + ": section '" + s + "' missing");
        if (!sections.containsKey("Properties")) return;

        List<?> allProps = (List<?>) item.get(entity ? "allProperties" : "properties");
        Map<String, Map<?, ?>> byProp = new TreeMap<>();
        for (Object p : allProps) byProp.put((String) ((Map<?, ?>) p).get("name"), (Map<?, ?>) p);
        Set<String> expectedInTable = new TreeSet<>();
        if (entity) for (Object p : (List<?>) item.get("ownProperties")) {
            Map<?, ?> m = (Map<?, ?>) p;
            if (((List<?>) m.get("fromTraits")).isEmpty()) expectedInTable.add((String) m.get("name"));
        } else expectedInTable.addAll(byProp.keySet());

        Set<String> rows = new TreeSet<>();
        List<Map<String, String>> tableRows = table(label, sections.get("Properties"));
        if (tableRows == null) return;
        for (Map<String, String> row : tableRows) {
            String prop = strip(row.get("name"));
            if (!rows.add(prop)) errors.add(label + ": duplicate table row '" + prop + "'");
            Map<?, ?> expected = byProp.get(prop);
            if (expected == null) { errors.add(label + ": table row '" + prop + "' is not a property of " + name); continue; }
            compare(label, prop, "type", strip(row.get("type")), (String) expected.get("type"));
            compare(label, prop, "mult.", strip(row.get("mult.")), (String) expected.get("multiplicity"));
            compare(label, prop, "opposite", strip(row.get("opposite")), expected.get("opposite") == null ? "" : (String) expected.get("opposite"));
            compare(label, prop, "derived", strip(row.get("derived")), (Boolean) expected.get("derived") ? "yes" : "");
            compare(label, prop, "container", strip(row.get("container")), (Boolean) expected.get("container") ? "yes" : "");
        }
        for (String p : expectedInTable)
            if (!rows.contains(p)) errors.add(label + ": property '" + p + "' missing from the Properties table");
        if (!entity) return;
        // inherited properties must be named (backticked or in a table cell) in the Inherited properties section
        List<String> inherited = outsideFences(sections.getOrDefault("Inherited properties", List.of()));
        Set<String> mentioned = new TreeSet<>(rows);
        Matcher m = CODE.matcher(String.join("\n", inherited));
        while (m.find()) mentioned.add(m.group(1));
        inherited.stream().filter(l -> l.startsWith("|")).forEach(l -> cells(l).forEach(c -> mentioned.add(strip(c))));
        for (String p : byProp.keySet())
            if (!mentioned.contains(p)) errors.add(label + ": property '" + p + "' not mentioned in Inherited properties");
    }

    static List<String> outsideFences(List<String> lines) {
        List<String> result = new ArrayList<>();
        boolean fenced = false;
        for (String l : lines) {
            if (l.startsWith("```")) fenced = !fenced;
            else if (!fenced) result.add(l);
        }
        return result;
    }

    static void compare(String label, String prop, String column, String found, String expected) {
        if (!found.equals(expected))
            errors.add(label + ": " + prop + " " + column + " is '" + found + "', inventory says '" + expected + "'");
    }

    /** Section title (second-level heading) to its lines, ignoring headings inside code fences. */
    static Map<String, List<String>> sections(List<String> lines) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        List<String> current = null;
        boolean fenced = false;
        for (String l : lines) {
            if (l.startsWith("```")) fenced = !fenced;
            if (!fenced && l.startsWith("## ")) { current = new ArrayList<>(); result.put(l.substring(3).trim(), current); }
            else if (current != null) current.add(l);
        }
        return result;
    }

    /** Rows of the first Markdown table of a section, keyed by the header names; null (with an error) if the table is malformed. */
    static List<Map<String, String>> table(String label, List<String> lines) {
        List<String> rows = lines.stream().filter(l -> l.startsWith("|")).toList();
        if (rows.size() < 2) { errors.add(label + ": Properties section has no table"); return null; }
        List<String> header = cells(rows.get(0));
        for (String col : COLUMNS)
            if (!header.contains(col)) { errors.add(label + ": Properties table has no '" + col + "' column"); return null; }
        List<Map<String, String>> result = new ArrayList<>();
        for (String r : rows.subList(2, rows.size())) {
            List<String> c = cells(r);
            if (c.size() < header.size()) { errors.add(label + ": short table row " + r); continue; }
            Map<String, String> row = new HashMap<>();
            for (String col : COLUMNS) row.put(col, c.get(header.indexOf(col)));
            result.add(row);
        }
        return result;
    }

    /** Cells of a table row; an escaped pipe (backslash, pipe) stays inside its cell. */
    static List<String> cells(String row) {
        String[] parts = row.split("(?<!\\\\)\\|", -1);
        return Arrays.stream(parts, 1, parts.length - 1).map(c -> c.replace("\\|", "|").trim()).toList();
    }

    /** Cell content without backticks, and a link replaced by its text. */
    static String strip(String cell) {
        return cell.replaceAll("\\[([^\\]]*)\\]\\([^)]*\\)", "$1").replace("`", "").trim();
    }

    // ---- links ----

    static void checkLinks(Path docs, Set<String> entities, Set<String> traits) throws IOException {
        List<Path> pages;
        try (var files = Files.walk(docs)) { pages = files.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".md")).sorted().toList(); }
        for (Path page : pages) {
            for (String l : outsideFences(Files.readAllLines(page))) {
                Matcher m = LINK.matcher(l.replaceAll("`[^`]*`", ""));
                while (m.find()) {
                    String target = m.group(1);
                    if (target.contains(":")) continue; // http:, mailto:
                    Path resolved = page.getParent().resolve(target).normalize();
                    if (Files.exists(resolved)) continue;
                    String entry = docs.relativize(page) + " -> " + target;
                    if (isPlanned(docs.relativize(resolved).toString(), entities, traits)) pending.add(entry);
                    else errors.add(docs.relativize(page) + ": broken link " + target);
                }
            }
        }
    }

    /** A page the plan expects but nobody wrote yet. */
    static boolean isPlanned(String path, Set<String> entities, Set<String> traits) {
        if (path.startsWith("entities/")) return entities.contains(path.substring(9).replace(".md", ""));
        if (path.startsWith("traits/")) return traits.contains(path.substring(7).replace(".md", ""));
        return path.equals("java-constructs.md") || path.equals("model.md") || path.startsWith("examples");
    }

    // ---- minimal JSON reader (objects, arrays, strings, true/false/null) ----

    static class Json {
        final String s;
        int i;
        Json(String s) { this.s = s; }

        Object value() {
            skip();
            char c = s.charAt(i);
            if (c == '{') {
                Map<String, Object> m = new LinkedHashMap<>();
                i++; skip();
                if (s.charAt(i) == '}') { i++; return m; }
                do { skip(); i++; String k = string(); skip(); i++; m.put(k, value()); skip(); } while (s.charAt(i++) == ',');
                return m;
            }
            if (c == '[') {
                List<Object> l = new ArrayList<>();
                i++; skip();
                if (s.charAt(i) == ']') { i++; return l; }
                do { l.add(value()); skip(); } while (s.charAt(i++) == ',');
                return l;
            }
            if (c == '"') { i++; return string(); }
            int start = i;
            while (Character.isLetterOrDigit(s.charAt(i))) i++;
            String word = s.substring(start, i);
            return switch (word) {
                case "null" -> null;
                case "true" -> true;
                case "false" -> false;
                default -> Long.valueOf(word);
            };
        }

        /** Reads a string whose opening quote is already consumed. */
        String string() {
            StringBuilder b = new StringBuilder();
            while (s.charAt(i) != '"') { if (s.charAt(i) == '\\') i++; b.append(s.charAt(i++)); }
            i++;
            return b.toString();
        }

        void skip() { while (Character.isWhitespace(s.charAt(i))) i++; }
    }
}
