package newervaine;

import newervaine.frontend.SourceParser;
import newervaine.model.FamixModel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;
import org.moosetechnology.model.famix.famixtraits.TAssociation;
import org.moosetechnology.model.famix.famixtraits.TSourceEntity;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Purpose: {@code --anchor entity} leaves every association without a source anchor and makes no anchor for them,
 * while the other entities keep exactly the anchors they have with {@code --anchor assoc}.
 * Collaborators: {@link SourceParser}, {@link FamixModel}, the worked examples.
 */
class AnchorOptionTest {

    private static FamixModel parse(String example, boolean anchorsAssociations) throws IOException {
        Path dir = Path.of("src/test/resources/examples", example);
        FamixModel model = new FamixModel();
        new SourceParser(new Options(List.of(dir), List.of(), Options.DEFAULT_JAVA_LEVEL, Options.DEFAULT_FORMAT,
                dir.resolve("unused"), dir, anchorsAssociations)).parseInto(model);
        return model;
    }

    private static List<TSourceEntity> anchored(FamixModel model, boolean associations) {
        return ((java.util.Collection<?>) model.repository().getElements()).stream()
                .filter(TSourceEntity.class::isInstance).map(TSourceEntity.class::cast)
                .filter(each -> each.getSourceAnchor() != null)
                .filter(each -> each instanceof TAssociation == associations)
                .toList();
    }

    @ParameterizedTest
    @ValueSource(strings = {"02-inheritance-interfaces", "03-generics", "05-lambdas-inner-classes"})
    void entityAnchorsNoAssociation(String example) throws IOException {
        FamixModel withAssociations = parse(example, true);
        FamixModel withoutAssociations = parse(example, false);

        assertTrue(!anchored(withAssociations, true).isEmpty(), "the example has anchored associations");
        assertEquals(List.of(), anchored(withoutAssociations, true));
        assertEquals(anchored(withAssociations, false).size(), anchored(withoutAssociations, false).size());
        assertEquals(anchored(withoutAssociations, false).size(),
                withoutAssociations.repository().all(IndexedFileAnchor.class).size(), "no anchor made for nothing");
    }
}
