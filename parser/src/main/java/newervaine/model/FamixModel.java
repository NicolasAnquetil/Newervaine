package newervaine.model;

import ch.akuhn.fame.MetaRepository;
import ch.akuhn.fame.Repository;
import org.moosetechnology.model.famix.famixjavaentities.FamixJavaEntitiesModel;
import org.moosetechnology.model.famix.famixjavaentities.Package;
import org.moosetechnology.model.famix.famixjavaentities.SourceLanguage;
import org.moosetechnology.model.famix.famixtraits.FamixTraitsModel;
import org.moosetechnology.model.famix.moose.MooseModel;
import org.moosetechnology.model.famix.moosequery.MooseQueryModel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Purpose: the FamixJava model under construction: a Fame {@link Repository} with the FamixJava metamodel,
 * the one {@link SourceLanguage} of the model, and the lookups the builder needs.
 * Collaborators: {@link ModelBuilder} fills it; the writers of {@code newervaine.output} export its repository.
 * Invariants: one entity per package, found by qualified name; nested packages (docs/entities/Package.md:
 * {@code java.lang} is {@code lang} whose parentPackage is {@code java}); the unnamed package is the Package
 * named {@value #DEFAULT_PACKAGE_NAME}; no source anchor on packages.
 * Main API: {@link #repository()}, {@link #packageNamed(String)}, {@link #defaultPackage()}.
 */
public final class FamixModel {

    public static final String DEFAULT_PACKAGE_NAME = "<default-package>";

    private final Repository repository;
    private final SourceLanguage sourceLanguage = new SourceLanguage();
    private final Map<String, Package> packages = new LinkedHashMap<>();

    public FamixModel() {
        MetaRepository metamodel = new MetaRepository();
        FamixTraitsModel.importInto(metamodel);
        MooseQueryModel.importInto(metamodel);
        MooseModel.importInto(metamodel);
        FamixJavaEntitiesModel.importInto(metamodel);
        repository = new Repository(metamodel);
        repository.add(sourceLanguage);
    }

    public Repository repository() {
        return repository;
    }

    public SourceLanguage sourceLanguage() {
        return sourceLanguage;
    }

    /** The unnamed package. */
    public Package defaultPackage() {
        return newPackage(DEFAULT_PACKAGE_NAME, null);
    }

    /** The analysed package with this qualified name ({@code a.b.c}), created with its ancestors if needed. */
    public Package packageNamed(String qualifiedName) {
        Package existing = packages.get(qualifiedName);
        if (existing != null) {
            return existing;
        }
        int lastDot = qualifiedName.lastIndexOf('.');
        if (lastDot < 0) {
            return newPackage(qualifiedName, null);
        }
        Package parent = packageNamed(qualifiedName.substring(0, lastDot));
        return newPackage(qualifiedName, parent);
    }

    private Package newPackage(String qualifiedName, Package parent) {
        Package existing = packages.get(qualifiedName);
        if (existing != null) {
            return existing;
        }
        Package created = new Package();
        created.setName(qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1));
        created.setIsStub(false);
        if (parent != null) {
            created.setParentPackage(parent);
        }
        packages.put(qualifiedName, created);
        repository.add(created);
        return created;
    }
}
