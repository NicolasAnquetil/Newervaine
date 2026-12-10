package newervaine.model;

import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.PackageDeclaration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Purpose: turns JDT CompilationUnits into FamixJava entities in a {@link FamixModel}.
 * Collaborators: {@link newervaine.frontend.SourceParser} calls it once per unit; writes into {@link FamixModel};
 * delegates to {@link TypeResolver} (binding to type entity, stubs), {@link MemberResolver} (binding to member
 * entity, stubs), {@link TypeDeclarationVisitor} (declared types and their anchors),
 * {@link AssociationVisitor} (declared methods, attributes, variables and their anchors, and the structural
 * associations of what it declares, created by {@link Associations}),
 * {@link MetricsVisitor} (cyclomaticComplexity and numberOfStatements of the methods),
 * {@link ReferencedTypesVisitor} (stubs for the referenced library types, methods and attributes),
 * {@link AnnotationVisitor} (AnnotationInstances and their attributes), {@link CommentAttacher} (Comments) and
 * {@link SourceAnchors}.
 * Invariants: one {@link TypeResolver} and one {@link MemberResolver} for the whole model, so a type or a
 * member has one entity across units.
 * Scope of this slice: Packages, types (declared and stubs), methods, attributes, variables and the anchors
 * of declared entities; Inheritance, Implementation, EntityTyping, Import, the exceptions of methods, Access,
 * Invocation and Reference, the TypeParameters, the Parametric* associations and their Concretizations, the
 * AnnotationInstances, the Comments and the stored metrics.
 * Main API: {@link #visit(CompilationUnit, Path, String)} for each unit, then {@link #finish()}.
 */
public final class ModelBuilder {

    private final FamixModel model;
    private final TypeResolver types;
    private final MemberResolver members;
    private final Associations associations;
    private final TypeLookup lookup;

    /** @param anchorsAssociations whether the associations get a source anchor (the named entities always do) */
    public ModelBuilder(FamixModel model, TypeLookup lookup, boolean anchorsAssociations) {
        this.model = model;
        this.lookup = lookup;
        this.types = new TypeResolver(model);
        this.members = new MemberResolver(model, types);
        this.associations = new Associations(model, types, members, anchorsAssociations);
    }

    /**
     * @param file the source file of the unit
     * @param fileName its path relative to the project root, with {@code /} separators
     */
    public void visit(CompilationUnit unit, Path file, String fileName) throws IOException {
        PackageDeclaration declaration = unit.getPackage();
        if (declaration == null) {
            model.defaultPackage();
        } else {
            model.packageNamed(declaration.getName().getFullyQualifiedName());
        }
        types.knowObject(unit.getAST().resolveWellKnownType("java.lang.Object"));
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        SourceAnchors anchors = new SourceAnchors(model, fileName, text, unit);
        unit.accept(new TypeDeclarationVisitor(types, anchors));
        AssociationVisitor declarations = new AssociationVisitor(types, members, anchors, associations);
        unit.accept(declarations);
        unit.accept(new MetricsVisitor(declarations.declared()));
        unit.accept(new ReferencedTypesVisitor(types, members));
        DeclaredEntities entities = new DeclaredEntities(model, types, declarations.declared());
        unit.accept(new AnnotationVisitor(model, types, members, anchors, entities, associations::defer));
        new CommentAttacher(model, anchors, entities).attach(unit);
    }

    /**
     * To call once after the last unit: creates the stubs of the unresolved types, whose kind needs all their
     * uses, then of their members.
     */
    public void finish() {
        types.createUnresolvedTypes(lookup);
        members.createUnresolvedMembers();
        associations.createDeferred();
    }
}
