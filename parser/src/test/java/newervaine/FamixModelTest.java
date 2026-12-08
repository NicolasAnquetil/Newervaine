package newervaine;

import newervaine.model.FamixModel;
import org.junit.jupiter.api.Test;
import org.moosetechnology.model.famix.famixjavaentities.SourceLanguage;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Purpose: the model holds exactly one SourceLanguage, before and after parsing.
 * Collaborators: {@link FamixModel}, {@link ExamplePackages}.
 */
class FamixModelTest {

    @Test
    void oneSourceLanguage() throws IOException {
        assertEquals(1, new FamixModel().repository().all(SourceLanguage.class).size());
        FamixModel parsed = ExamplePackages.parse(ExamplePackages.example("02-inheritance-interfaces"));
        assertEquals(1, parsed.repository().all(SourceLanguage.class).size());
    }
}
