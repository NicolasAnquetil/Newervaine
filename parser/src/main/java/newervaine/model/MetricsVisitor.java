package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AnnotationTypeMemberDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.Block;
import org.eclipse.jdt.core.dom.CatchClause;
import org.eclipse.jdt.core.dom.ConditionalExpression;
import org.eclipse.jdt.core.dom.DoStatement;
import org.eclipse.jdt.core.dom.EnhancedForStatement;
import org.eclipse.jdt.core.dom.EnumConstantDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.ForStatement;
import org.eclipse.jdt.core.dom.IfStatement;
import org.eclipse.jdt.core.dom.LambdaExpression;
import org.eclipse.jdt.core.dom.MarkerAnnotation;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.NormalAnnotation;
import org.eclipse.jdt.core.dom.RecordDeclaration;
import org.eclipse.jdt.core.dom.SingleMemberAnnotation;
import org.eclipse.jdt.core.dom.Statement;
import org.eclipse.jdt.core.dom.SwitchCase;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.WhileStatement;
import org.moosetechnology.model.famix.famixjavaentities.Method;
import org.moosetechnology.model.famix.famixjavaentities.NamedEntity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * Purpose: gives the methods of a compilation unit their {@code cyclomaticComplexity} and
 * {@code numberOfStatements} (docs/metrics.md, decisions on #18). Never sets {@code numberOfConditionals}.
 * Collaborators: {@link ModelBuilder} runs it on each unit after {@link AssociationVisitor}, whose
 * {@code declared()} map gives the Method (or initialization block) of each declaration node.
 * Invariants: a stack of counters, the top one owns what is found. A method and an initialization block push
 * their own counter and set the metrics at their end. A field initializer, an enum constant, a lambda, an
 * anonymous class, an annotation and the default of an annotation type member push a counter that is thrown
 * away: what they hold is not counted in the enclosing method. A method of a local or anonymous class pushes its
 * own, so it counts for itself. The {@code <Initializer>} of the field initializers has no metric (the worked
 * examples show none).
 * Counting rules: cyclomaticComplexity is 1 plus the number of {@code if}, {@code for}, enhanced {@code for},
 * {@code while}, {@code do}, {@code catch}, ternary {@code ?:} and {@code case} labels (each {@code case}, not
 * {@code default}, of a switch statement or expression; fall-through labels one each; {@code case 1, 2 ->} one).
 * {@code &&} and {@code ||} do not count.
 * numberOfStatements is the number of JDT statements except blocks and switch labels. A labeled statement, its
 * body, an empty {@code ;}, a local class declaration, a {@code yield} and the body of a switch rule written as an
 * expression ({@code case 1 -> x = 1;}, {@code case 1 -> "a";}, an implicit yield) count one each.
 * An abstract method has 1 and 0.
 * Main API: used as an {@link ASTVisitor} ({@code unit.accept(visitor)}).
 */
final class MetricsVisitor extends ASTVisitor {

    /** The branches and statements found in one method, or in what is not counted. */
    private static final class Counter {
        int branches;
        int statements;
    }

    private final Map<ASTNode, NamedEntity> declared;
    private final Deque<Counter> counters = new ArrayDeque<>();

    MetricsVisitor(Map<ASTNode, NamedEntity> declared) {
        this.declared = declared;
        counters.push(new Counter());
    }

    private static void set(Method method, Counter counter) {
        method.setCyclomaticComplexity(1 + counter.branches);
        method.setNumberOfStatements(counter.statements);
    }

    @Override
    public void preVisit(ASTNode node) {
        if (node instanceof Statement && !(node instanceof Block) && !(node instanceof SwitchCase)) {
            counters.getFirst().statements++;
        }
    }

    @Override
    public boolean visit(RecordDeclaration node) {
        return false;
    }

    @Override
    public boolean visit(MethodDeclaration node) {
        if (!declared.containsKey(node)) {
            return false; // invalid source: the method was skipped
        }
        counters.push(new Counter());
        return true;
    }

    @Override
    public void endVisit(MethodDeclaration node) {
        if (declared.containsKey(node)) {
            set((Method) declared.get(node), counters.pop());
        }
    }

    @Override
    public boolean visit(org.eclipse.jdt.core.dom.Initializer node) {
        counters.push(new Counter());
        return true;
    }

    @Override
    public void endVisit(org.eclipse.jdt.core.dom.Initializer node) {
        set((Method) declared.get(node), counters.pop());
    }

    /**
     * A field initializer and an enum constant belong to the {@code <Initializer>} of the type, which has no metric
     * (the worked examples show none): what they hold is not counted in anything.
     */
    @Override
    public boolean visit(VariableDeclarationFragment node) {
        return node.getParent() instanceof FieldDeclaration && node.getInitializer() != null ? discard() : true;
    }

    @Override
    public void endVisit(VariableDeclarationFragment node) {
        if (node.getParent() instanceof FieldDeclaration && node.getInitializer() != null) {
            counters.pop();
        }
    }

    @Override
    public boolean visit(EnumConstantDeclaration node) {
        return discard();
    }

    @Override
    public void endVisit(EnumConstantDeclaration node) {
        counters.pop();
    }

    // what is not counted in the enclosing method

    @Override
    public boolean visit(LambdaExpression node) {
        return discard();
    }

    @Override
    public void endVisit(LambdaExpression node) {
        counters.pop();
    }

    @Override
    public boolean visit(AnonymousClassDeclaration node) {
        return discard();
    }

    @Override
    public void endVisit(AnonymousClassDeclaration node) {
        counters.pop();
    }

    @Override
    public boolean visit(AnnotationTypeMemberDeclaration node) {
        return discard();
    }

    @Override
    public void endVisit(AnnotationTypeMemberDeclaration node) {
        counters.pop();
    }

    @Override
    public boolean visit(MarkerAnnotation node) {
        return false;
    }

    @Override
    public boolean visit(NormalAnnotation node) {
        return false;
    }

    @Override
    public boolean visit(SingleMemberAnnotation node) {
        return false;
    }

    private boolean discard() {
        counters.push(new Counter());
        return true;
    }

    // the branches

    @Override
    public boolean visit(IfStatement node) {
        return branch();
    }

    @Override
    public boolean visit(ForStatement node) {
        return branch();
    }

    @Override
    public boolean visit(EnhancedForStatement node) {
        return branch();
    }

    @Override
    public boolean visit(WhileStatement node) {
        return branch();
    }

    @Override
    public boolean visit(DoStatement node) {
        return branch();
    }

    @Override
    public boolean visit(CatchClause node) {
        return branch();
    }

    @Override
    public boolean visit(ConditionalExpression node) {
        return branch();
    }

    @Override
    public boolean visit(SwitchCase node) {
        return node.isDefault() || branch();
    }

    private boolean branch() {
        counters.getFirst().branches++;
        return true;
    }
}
