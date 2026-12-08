package newervaine;

import newervaine.model.FamixModel;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;
import org.moosetechnology.model.famix.famixjavaentities.Type;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * Purpose: test helper. Describes one stored metric of a model as text rows, one per Type or Method that holds the
 * metric: {@code Kind key = value}; the key of a Method is {@code Type.signature} (as in {@link MemberRows}), of a
 * Type its name. An entity without the metric has no row, so a row missing or too many shows what was (not) set.
 * Collaborators: {@link MemberRows}.
 * Main API: {@link #rows(FamixModel, Function)} (a sorted list), with one of {@link #LINES}, {@link #COMPLEXITY},
 * {@link #STATEMENTS}, {@link #CONDITIONALS}.
 */
final class MetricRows {

    static final Function<NamedEntity, Number> LINES = e -> e instanceof Method m
            ? m.getNumberOfLinesOfCode() : ((Type) e).getNumberOfLinesOfCode();
    static final Function<NamedEntity, Number> COMPLEXITY = e -> e instanceof Method m
            ? m.getCyclomaticComplexity() : null;
    static final Function<NamedEntity, Number> STATEMENTS = e -> e instanceof Method m
            ? m.getNumberOfStatements() : null;
    static final Function<NamedEntity, Number> CONDITIONALS = e -> e instanceof Method m
            ? m.getNumberOfConditionals() : null;

    private MetricRows() {
    }

    static List<String> rows(FamixModel model, Function<NamedEntity, Number> metric) {
        List<NamedEntity> entities = new ArrayList<>();
        entities.addAll(model.repository().all(Type.class));
        entities.addAll(model.repository().all(Method.class));
        List<String> rows = new ArrayList<>();
        for (NamedEntity entity : entities) {
            Number value = metric.apply(entity);
            if (value != null) {
                String key = entity instanceof Method ? MemberRows.key(entity)
                        : entity.getClass().getSimpleName() + " " + entity.getName();
                rows.add(key + " = " + value);
            }
        }
        Collections.sort(rows);
        return rows;
    }
}
