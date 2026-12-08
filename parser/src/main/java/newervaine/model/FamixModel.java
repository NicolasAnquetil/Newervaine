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
 * Invariants: one entity per package, found by qualified name (isStub for the packages of library types);
 * nested packages (docs/entities/Package.md:
 * {@code java.lang} is {@code lang} whose parentPackage is {@code java}); the unnamed package is the Package
 * named {@value #DEFAULT_PACKAGE_NAME}; no source anchor on packages.
 * The repository keeps insertion order, so the output is the same for the same input.
 * Main API: {@link #repository()}, {@link #metamodel()}, {@link #packageNamed(String)}, {@link #stubPackageNamed(String)},
 * {@link #defaultPackage()}.
 */
public final class FamixModel {

    public static final String DEFAULT_PACKAGE_NAME = "<default-package>";

    private final Repository repository;
    private final SourceLanguage sourceLanguage = new SourceLanguage();
    private final Map<String, Package> packages = new LinkedHashMap<>();

    public FamixModel() {
        repository = new OrderedRepository(metamodel());
        repository.add(sourceLanguage);
    }

    /** The FamixJava metamodel (FM3 descriptions of the FamixJava, Moose and trait classes). */
    public static MetaRepository metamodel() {
        MetaRepository metamodel = new MetaRepository();
        FamixTraitsModel.importInto(metamodel);
        MooseQueryModel.importInto(metamodel);
        MooseModel.importInto(metamodel);
        FamixJavaEntitiesModel.importInto(metamodel);
        return metamodel;
    }

    public Repository repository() {
        return repository;
    }

    public SourceLanguage sourceLanguage() {
        return sourceLanguage;
    }

    /** The unnamed package. */
    public Package defaultPackage() {
        return packageNamed(DEFAULT_PACKAGE_NAME);
    }

    /** The analysed package with this qualified name ({@code a.b.c}), created with its ancestors if needed. */
    public Package packageNamed(String qualifiedName) {
        return packageNamed(qualifiedName, false);
    }

    /**
     * The package of a library (stub) type with this qualified name, created with its ancestors if needed.
     * If the analysed code declares the same package, this is the same entity and it is not a stub.
     */
    public Package stubPackageNamed(String qualifiedName) {
        return packageNamed(qualifiedName, true);
    }

    private Package packageNamed(String qualifiedName, boolean stub) {
        Package existing = packages.get(qualifiedName);
        if (existing != null) {
            if (!stub && existing.getIsStub()) {
                declare(existing);
            }
            return existing;
        }
        Package created = new Package();
        int lastDot = qualifiedName.lastIndexOf('.');
        created.setName(qualifiedName.substring(lastDot + 1));
        created.setIsStub(stub);
        if (lastDot >= 0) {
            created.setParentPackage(packageNamed(qualifiedName.substring(0, lastDot), stub));
        }
        packages.put(qualifiedName, created);
        repository.add(created);
        return created;
    }

    /** A package first seen as a library package is declared by the analysed code: it and its ancestors are not stubs. */
    private static void declare(Package aPackage) {
        aPackage.setIsStub(false);
        if (aPackage.getParentPackage() != null) {
            declare((Package) aPackage.getParentPackage());
        }
    }
}
