import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.stream.*;

/**
 * Extracts the FamixJava metamodel inventory from the generated metamodel sources.
 * Usage: java tools/MetamodelInventory.java [sourcesDir]   (run from the repository root)
 * Reads famixjavaentities/ and famixtraits/ under sourcesDir; writes docs/metamodel.json and docs/metamodel.md.
 * Only reads declarations (extends/implements, @FamePackage, @FameProperty on getters); output is sorted.
 */
public class MetamodelInventory {

    record Prop(String owner, String name, String type, boolean many, String opposite, boolean derived, boolean container) {}

    /** A class or interface. For a class, parents = implemented traits; for an interface, parents = extended traits. */
    record Decl(String name, boolean isClass, String dir, String pkg, String superclass, List<String> parents, List<Prop> props) {}

    /** One property of an entity, with the class that re-declares it (null if none) and the traits declaring it. */
    record Row(Prop prop, String declaredIn, List<String> traits) {}

    static final String DEFAULT_DIR = System.getProperty("user.home")
            + "/git/moosetechnology/VerveineJ/app/src/main/java/org/moosetechnology/model/famix";
    static final Pattern HEADER = Pattern.compile(
            "public\\s+(class|interface)\\s+(\\w+)(?:\\s+extends\\s+([\\w.,\\s]+?))?(?:\\s+implements\\s+([\\w.,\\s]+?))?\\s*\\{");
    static final Pattern PROP = Pattern.compile(
            "@FameProperty\\(([^)]*)\\)\\s*(?:@\\w+(?:\\([^)]*\\))?\\s*)*public\\s+(\\S+)\\s+get\\w+\\(");
    static final Pattern ATTR = Pattern.compile("(\\w+)\\s*=\\s*\"?([^\",]*)\"?");

    static final Map<String, Decl> decls = new TreeMap<>();
    static final List<String> nonEntities = new ArrayList<>();
    /** Names declared in both folders (TClassMetrics): the one in famixjavaentities is keyed "famixjavaentities.Name". */
    static final Set<String> clashes = new TreeSet<>();
    /** Traits named by entities but declared outside the two folders (org.moosetechnology.model.famix.moosequery). */
    static final Set<String> externalTraits = new TreeSet<>();
    static final Set<String> findings = new TreeSet<>();

    public static void main(String[] args) throws IOException, InterruptedException {
        Path src = Path.of(args.length > 0 ? args[0] : DEFAULT_DIR);
        try (var a = Files.list(src.resolve("famixjavaentities")); var b = Files.list(src.resolve("famixtraits"))) {
            Set<String> inTraits = b.map(f -> f.getFileName().toString()).collect(Collectors.toSet());
            a.map(f -> f.getFileName().toString()).filter(inTraits::contains).forEach(clashes::add);
        }
        for (String dir : List.of("famixjavaentities", "famixtraits")) {
            try (var files = Files.list(src.resolve(dir))) {
                for (Path f : files.sorted().toList()) load(f, dir);
            }
        }
        String commit = git(root(src), "rev-parse", "--short", "HEAD");
        if (!git(root(src), "status", "--porcelain").isEmpty()) commit += "-dirty";

        List<Decl> entities = decls.values().stream().filter(MetamodelInventory::isEntity).toList();
        Set<String> used = new TreeSet<>();
        for (Decl e : entities) used.addAll(traitsOf(e));
        List<String> external = used.stream().filter(t -> !decls.containsKey(t)).toList();
        used.removeAll(external);
        externalTraits.addAll(external);
        List<Decl> traits = decls.values().stream().filter(d -> !isEntity(d)).toList();
        List<String> unused = traits.stream().map(Decl::name).filter(n -> !used.contains(n)).toList();
        checkOpposites();
        checkRedeclarations();

        Files.createDirectories(Path.of("docs"));
        Files.writeString(Path.of("docs/metamodel.json"), json(0, jsonModel(commit, entities, traits, used, unused)) + "\n");
        Files.writeString(Path.of("docs/metamodel.md"), markdown(commit, entities, traits, used, unused));

        System.out.printf("%d entities, %d traits (%d used by entities, %d unused), %d inconsistencies%n",
                entities.size(), traits.size(), used.size(), unused.size(), findings.size());
        findings.forEach(System.out::println);
    }

    // ---- loading ----

    static void load(Path file, String dir) throws IOException {
        String name = file.getFileName().toString().replace(".java", "");
        if (name.endsWith("Group") || name.endsWith("Model")) { nonEntities.add(dir + "/" + name); return; }
        String text = Files.readString(file);
        Matcher h = HEADER.matcher(text);
        h.find();
        boolean isClass = h.group(1).equals("class");
        List<String> parents = names(isClass ? h.group(4) : h.group(3)).stream().map(n -> key(text, dir, n)).sorted().toList();
        String superclass = isClass ? key(text, dir, h.group(3).trim()) : null;
        Matcher pkg = Pattern.compile("@FamePackage\\(\"([^\"]*)\"\\)").matcher(text);
        pkg.find();
        List<Prop> props = new ArrayList<>();
        Matcher m = PROP.matcher(text);
        name = key(text, dir, name);
        while (m.find()) props.add(prop(name, m.group(1), m.group(2)));
        if (decls.put(name, new Decl(name, isClass, dir, pkg.group(1), superclass, parents, props)) != null)
            throw new IllegalStateException("duplicate name " + name);
    }

    /** Key of a type named in a file of dir: a clashing name is local to the file's folder unless imported from famixtraits. */
    static String key(String text, String dir, String name) {
        boolean local = dir.equals("famixjavaentities") && !text.contains(".famixtraits." + name + ";");
        return clashes.contains(name + ".java") && local ? "famixjavaentities." + name : name;
    }

    static List<String> names(String list) {
        return list == null ? List.of() : Arrays.stream(list.split(",")).map(String::trim).sorted().toList();
    }

    static Prop prop(String owner, String attrs, String type) {
        Map<String, String> a = new HashMap<>();
        Matcher m = ATTR.matcher(attrs);
        while (m.find()) a.put(m.group(1), m.group(2).trim());
        boolean many = type.startsWith("Collection<");
        String element = many ? type.substring("Collection<".length(), type.length() - 1) : type;
        return new Prop(owner, a.get("name"), element, many, a.get("opposite"),
                "true".equals(a.get("derived")), "true".equals(a.get("container")));
    }

    // ---- model ----

    static boolean isEntity(Decl d) { return d.isClass() && d.dir().equals("famixjavaentities"); }

    /** Transitive traits of an entity (through its superclasses) or of a trait (through extends), sorted, itself excluded. */
    static Set<String> traitsOf(Decl d) {
        Set<String> result = new TreeSet<>();
        if (superOf(d) != null) result.addAll(traitsOf(superOf(d)));
        for (String p : d.parents()) {
            result.add(p);
            if (decls.containsKey(p)) result.addAll(traitsOf(decls.get(p))); // else external (TEntityMetaLevelDependency)
        }
        return result;
    }

    /** Superclass declaration, null for an interface or an external superclass. */
    static Decl superOf(Decl d) { return d.isClass() ? decls.get(d.superclass()) : null; }

    static List<Decl> classChain(Decl e) {
        List<Decl> chain = new ArrayList<>();
        for (Decl d = e; d != null; d = superOf(d)) chain.add(d);
        return chain;
    }

    static Optional<Prop> declaredBy(Decl d, String propName) {
        return d.props().stream().filter(p -> p.name().equals(propName)).findFirst();
    }

    static List<String> declaringTraits(Collection<String> traits, String propName) {
        return traits.stream().filter(t -> decls.containsKey(t) && declaredBy(decls.get(t), propName).isPresent()).sorted().toList();
    }

    /** All properties of an entity or trait, inherited included, by name. */
    static Map<String, Row> allProperties(Decl d) {
        Set<String> traits = traitsOf(d);
        Map<String, Row> rows = new TreeMap<>();
        for (Decl c : classChain(d)) // nearest class first: it wins
            for (Prop p : c.props()) rows.putIfAbsent(p.name(), new Row(p, c.name(), declaringTraits(traits, p.name())));
        for (String t : traits)
            if (decls.containsKey(t)) for (Prop p : decls.get(t).props())
                rows.putIfAbsent(p.name(), new Row(p, null, declaringTraits(traits, p.name())));
        return rows;
    }

    static List<Row> ownProperties(Decl d) {
        Set<String> traits = traitsOf(d);
        return d.props().stream().sorted(Comparator.comparing(Prop::name))
                .map(p -> new Row(p, d.name(), declaringTraits(traits, p.name()))).toList();
    }

    static void checkOpposites() {
        for (Decl d : decls.values())
            for (Prop p : d.props()) {
                if (p.opposite() == null) continue;
                String where = d.name() + "." + p.name() + " (opposite " + p.opposite() + " on " + p.type() + "): ";
                Decl target = decls.get(p.type());
                if (target == null) { findings.add(where + "target type is not in the metamodel"); continue; }
                Row back = allProperties(target).get(p.opposite());
                if (back == null) findings.add(where + "opposite missing on target");
                else if (!p.name().equals(back.prop().opposite()))
                    findings.add(where + "opposite does not point back (it points to " + back.prop().opposite() + ")");
            }
    }

    static boolean sameDefinition(Prop a, Prop b) {
        return a.type().equals(b.type()) && a.many() == b.many() && Objects.equals(a.opposite(), b.opposite())
                && a.derived() == b.derived() && a.container() == b.container();
    }

    static String definition(Prop p) {
        return p.type() + (p.many() ? " many" : " one") + ", opposite " + p.opposite()
                + ", derived " + p.derived() + ", container " + p.container();
    }

    /** Reports properties redeclared differently from the one they override, and properties given by several traits to one entity. */
    static void checkRedeclarations() {
        for (Decl d : decls.values()) {
            List<Decl> sources = new ArrayList<>(classChain(d).stream().skip(1).toList());
            traitsOf(d).stream().filter(decls::containsKey).forEach(t -> sources.add(decls.get(t)));
            for (Prop p : d.props())
                for (Decl s : sources)
                    declaredBy(s, p.name()).filter(q -> !sameDefinition(p, q)).ifPresent(q -> findings.add(
                            d.name() + "." + p.name() + " redeclared differently from " + s.name() + ": [" + definition(p) + "] vs [" + definition(q) + "]"));
            if (!isEntity(d)) continue;
            Set<String> traits = traitsOf(d);
            Set<String> names = new TreeSet<>();
            traits.stream().filter(decls::containsKey).forEach(t -> decls.get(t).props().forEach(p -> names.add(p.name())));
            for (String n : names) {
                List<String> from = declaringTraits(traits, n);
                if (from.size() > 1) findings.add(d.name() + "." + n + " provided by several traits: " + String.join(", ", from));
            }
        }
    }

    static String root(Path p) {
        Path r = p.toAbsolutePath();
        while (!Files.exists(r.resolve(".git"))) r = r.getParent();
        return r.toString();
    }

    static String git(String repo, String... args) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>(List.of("git", "-C", repo));
        cmd.addAll(List.of(args));
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes()).trim();
        if (p.waitFor() != 0) throw new IllegalStateException(cmd + " failed: " + out);
        return out;
    }

    // ---- JSON ----

    static Map<String, Object> propJson(Prop p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("owner", p.owner()); m.put("name", p.name()); m.put("type", p.type()); m.put("multiplicity", p.many() ? "many" : "one");
        m.put("opposite", p.opposite()); m.put("derived", p.derived()); m.put("container", p.container());
        return m;
    }

    static Map<String, Object> rowJson(Row r) {
        Map<String, Object> m = propJson(r.prop());
        m.put("declaredIn", r.declaredIn()); m.put("fromTraits", r.traits());
        return m;
    }

    static Map<String, Object> jsonModel(String commit, List<Decl> entities, List<Decl> traits, Set<String> used, List<String> unused) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("sourceCommit", commit);
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("entities", entities.size()); counts.put("traits", traits.size()); counts.put("usedTraits", used.size());
        counts.put("unusedTraits", unused.size()); counts.put("inconsistencies", findings.size());
        root.put("counts", counts);
        root.put("externalTraits", new ArrayList<>(externalTraits));
        root.put("nonEntities", nonEntities.stream().sorted().toList());
        List<Object> es = new ArrayList<>();
        for (Decl e : entities) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", e.name()); m.put("package", e.pkg()); m.put("superclass", e.superclass());
            m.put("superclassExternal", !decls.containsKey(e.superclass()));
            m.put("traits", e.parents()); m.put("transitiveTraits", new ArrayList<>(traitsOf(e)));
            m.put("ownProperties", ownProperties(e).stream().map(MetamodelInventory::rowJson).toList());
            m.put("allProperties", allProperties(e).values().stream().map(MetamodelInventory::rowJson).toList());
            es.add(m);
        }
        root.put("entities", es);
        List<Object> ts = new ArrayList<>();
        for (Decl t : traits) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", t.name()); m.put("package", t.pkg()); m.put("extends", t.parents());
            m.put("usedByEntities", used.contains(t.name()));
            m.put("properties", t.props().stream().sorted(Comparator.comparing(Prop::name)).map(MetamodelInventory::propJson).toList());
            ts.add(m);
        }
        root.put("traits", ts);
        root.put("usedTraits", new ArrayList<>(used));
        root.put("unusedTraits", unused);
        root.put("properties", decls.values().stream().flatMap(d -> d.props().stream().sorted(Comparator.comparing(Prop::name)))
                .map(MetamodelInventory::propJson).toList());
        root.put("inconsistencies", new ArrayList<>(findings));
        return root;
    }

    static String json(int level, Object o) {
        String pad = "  ".repeat(level + 1), end = "  ".repeat(level);
        if (o == null) return "null";
        if (o instanceof Map<?, ?> m) {
            if (m.isEmpty()) return "{}";
            return m.entrySet().stream().map(e -> pad + "\"" + e.getKey() + "\": " + json(level + 1, e.getValue()))
                    .collect(Collectors.joining(",\n", "{\n", "\n" + end + "}"));
        }
        if (o instanceof Collection<?> c) {
            if (c.isEmpty()) return "[]";
            return c.stream().map(e -> pad + json(level + 1, e)).collect(Collectors.joining(",\n", "[\n", "\n" + end + "]"));
        }
        if (o instanceof String s) return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        return o.toString();
    }

    // ---- Markdown ----

    static String markdown(String commit, List<Decl> entities, List<Decl> traits, Set<String> used, List<String> unused) {
        StringBuilder b = new StringBuilder();
        b.append("# FamixJava metamodel inventory\n\n");
        b.append("Generated by `tools/MetamodelInventory.java` from the metamodel sources; do not edit.\n\n");
        b.append("- Source commit (VerveineJ): `").append(commit).append("`\n");
        b.append("- Entities: ").append(entities.size()).append("\n");
        b.append("- Traits: ").append(traits.size()).append(" (").append(used.size()).append(" used by entities, ")
                .append(unused.size()).append(" unused)\n");
        b.append("- Properties declared: ").append(decls.values().stream().mapToInt(d -> d.props().size()).sum()).append("\n");
        b.append("- Inconsistencies: ").append(findings.size()).append("\n\n");
        b.append("Non-entities, ignored (model classes and `*Group` classes): ")
                .append(nonEntities.stream().sorted().map(n -> "`" + n + "`").collect(Collectors.joining(", "))).append("\n\n");
        b.append("Traits include the interfaces declared in `famixjavaentities/` (e.g. `TBound`). ")
                .append("Entities extending an external class (`Entity`) record it as external. ")
                .append("Traits declared outside the sources (not counted, properties unknown): ").append(list(new ArrayList<>(externalTraits))).append(".\n\n");

        b.append("## Consistency report\n\n");
        if (findings.isEmpty()) b.append("No inconsistency.\n\n");
        findings.forEach(f -> b.append("- ").append(f).append("\n"));
        b.append("\n## Traits used by entities (").append(used.size()).append(")\n\n");
        b.append(used.stream().map(t -> "`" + t + "`").collect(Collectors.joining(", "))).append("\n\n");
        b.append("## Traits not used by entities (").append(unused.size()).append(")\n\n");
        b.append(unused.stream().map(t -> "`" + t + "`").collect(Collectors.joining(", "))).append("\n\n");

        for (Decl e : entities) {
            b.append("## Entity ").append(e.name()).append("\n\n");
            b.append("- Package: ").append(e.pkg()).append("\n");
            b.append("- Superclass: `").append(e.superclass()).append("`").append(decls.containsKey(e.superclass()) ? "" : " (external)").append("\n");
            b.append("- Traits (direct): ").append(list(e.parents())).append("\n");
            b.append("- Traits (transitive): ").append(list(new ArrayList<>(traitsOf(e)))).append("\n\n");
            b.append("Own properties:\n\n");
            table(b, ownProperties(e), false);
            b.append("All properties (inherited included):\n\n");
            table(b, new ArrayList<>(allProperties(e).values()), true);
        }
        for (Decl t : traits) {
            if (!used.contains(t.name())) continue;
            b.append("## Trait ").append(t.name()).append("\n\n");
            b.append("- Package: ").append(t.pkg()).append("\n");
            b.append("- Extends: ").append(list(t.parents())).append("\n");
            b.append("- Implemented directly by: ").append(list(entities.stream().filter(e -> e.parents().contains(t.name())).map(Decl::name).toList())).append("\n\n");
            table(b, t.props().stream().sorted(Comparator.comparing(Prop::name)).map(p -> new Row(p, t.name(), List.of())).toList(), false);
        }
        return b.toString();
    }

    static String list(List<String> names) {
        return names.isEmpty() ? "none" : names.stream().map(n -> "`" + n + "`").collect(Collectors.joining(", "));
    }

    static void table(StringBuilder b, List<Row> rows, boolean withOrigin) {
        if (rows.isEmpty()) { b.append("None.\n\n"); return; }
        b.append("| Name | Type | Mult. | Opposite | Derived | Container |").append(withOrigin ? " Declared in | From traits |" : " From traits |").append("\n");
        b.append("|---|---|---|---|---|---|").append(withOrigin ? "---|---|" : "---|").append("\n");
        for (Row r : rows) {
            Prop p = r.prop();
            b.append("| ").append(p.name()).append(" | ").append(p.type()).append(" | ").append(p.many() ? "many" : "one")
                    .append(" | ").append(p.opposite() == null ? "" : p.opposite()).append(" | ").append(p.derived() ? "yes" : "")
                    .append(" | ").append(p.container() ? "yes" : "").append(" | ");
            if (withOrigin) b.append(r.declaredIn() == null ? "" : r.declaredIn()).append(" | ");
            b.append(String.join(", ", r.traits())).append(" |\n");
        }
        b.append("\n");
    }
}
