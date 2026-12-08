package newervaine.model;

import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.PackageDeclaration;

/**
 * Purpose: turns JDT CompilationUnits into FamixJava entities in a {@link FamixModel}.
 * Collaborators: {@link newervaine.frontend.SourceParser} calls it once per unit; writes into {@link FamixModel}.
 * Scope of this slice: only Packages, from package declarations (an unit without declaration is in the
 * default package).
 * Main API: {@link #visit(CompilationUnit)}.
 */
public final class ModelBuilder {

    private final FamixModel model;

    public ModelBuilder(FamixModel model) {
        this.model = model;
    }

    public void visit(CompilationUnit unit) {
        PackageDeclaration declaration = unit.getPackage();
        if (declaration == null) {
            model.defaultPackage();
        } else {
            model.packageNamed(declaration.getName().getFullyQualifiedName());
        }
    }
}
