package newervaine;

import newervaine.model.FamixModel;

import java.util.Map;

/**
 * Purpose: public door to {@link ExamplePackages} for tests in other packages.
 * Collaborators: {@link ExamplePackages}.
 * Main API: {@link #packagesOf(FamixModel)}.
 */
public final class ExamplePackagesAccess {

    private ExamplePackagesAccess() {
    }

    public static Map<String, Boolean> packagesOf(FamixModel model) {
        return ExamplePackages.packagesOf(model);
    }
}
