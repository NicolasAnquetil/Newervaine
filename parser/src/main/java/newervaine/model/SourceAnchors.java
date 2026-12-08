package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.BodyDeclaration;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;

import java.util.List;

/**
 * Purpose: builds the {@link IndexedFileAnchor}s of one source file (docs/entities/IndexedFileAnchor.md).
 * JDT positions are char offsets in the text; an anchor holds UTF-8 byte positions, counted from 1, with
 * {@code endPos} the last byte of the element (inclusive).
 * Collaborators: {@link FamixModel} (the anchors are added to its repository), {@link ModelBuilder} creates
 * one per compilation unit, the AST visitors use it.
 * Invariants: {@code fileName} is the path relative to the project root, with {@code /}
 * separators; {@code encoding} is always {@code UTF-8}; the text is the file as JDT parsed it.
 * Main API: {@link #ofDeclaration(BodyDeclaration)} (first modifier or annotation to the closing brace,
 * Javadoc excluded), {@link #ofDeclarator}, {@link #ofSpan}, {@link #ofNode(ASTNode)}, {@link #ofRange(int, int)}.
 */
final class SourceAnchors {

    static final String ENCODING = "UTF-8";

    private final FamixModel model;
    private final String fileName;
    private final String text;
    /** {@code bytesBefore[i]}: number of UTF-8 bytes of the {@code i} first chars of the text. */
    private final int[] bytesBefore;

    SourceAnchors(FamixModel model, String fileName, String text) {
        this.model = model;
        this.fileName = fileName;
        this.text = text;
        this.bytesBefore = new int[text.length() + 1];
        for (int i = 0; i < text.length(); i++) {
            bytesBefore[i + 1] = bytesBefore[i] + utf8Length(text.charAt(i));
        }
    }

    /** UTF-8 bytes of one UTF-16 char; a surrogate pair (4 bytes) counts 2 bytes for each half. */
    private static int utf8Length(char c) {
        if (c < 0x80) {
            return 1;
        }
        if (c < 0x800) {
            return 2;
        }
        return Character.isSurrogate(c) ? 2 : 3;
    }

    String fileName() {
        return fileName;
    }

    /** The anchor of a declaration: from its first modifier or annotation (else its first token, Javadoc excluded) to its end. */
    IndexedFileAnchor ofDeclaration(BodyDeclaration declaration) {
        return ofRange(declarationStart(declaration), end(declaration));
    }

    /**
     * The anchor of one declarator of a field declaration ({@code int a, b;}): from the start of the declaration
     * to the end of this declarator, the {@code ;} included for the last one (a choice made here, the docs do not
     * cover it). For a single declarator, the whole declaration.
     */
    IndexedFileAnchor ofDeclarator(BodyDeclaration declaration, VariableDeclarationFragment fragment) {
        boolean last = declaration instanceof FieldDeclaration field && field.fragments().getLast() == fragment;
        return ofRange(declarationStart(declaration), last ? end(declaration) : end(fragment));
    }

    /** The anchor from the start of one node to the end of another ({@code from} and {@code to} may be the same). */
    IndexedFileAnchor ofSpan(ASTNode from, ASTNode to) {
        return ofRange(from.getStartPosition(), end(to));
    }

    /** The position (char offset) of the first {@code keyword} at or after {@code from}. */
    int indexOf(String keyword, int from) {
        return text.indexOf(keyword, from);
    }

    /** The source text of the chars {@code startChar} (inclusive) to {@code endChar} (exclusive). */
    String textOf(int startChar, int endChar) {
        return text.substring(startChar, endChar);
    }

    /** The source text of a node, as written. */
    String textOf(ASTNode node) {
        return textOf(node.getStartPosition(), end(node));
    }

    /** The char offset just after this node. */
    static int endOf(ASTNode node) {
        return end(node);
    }

    /** The anchor from the start of a call statement ({@code this(...);}) to its closing parenthesis, the {@code ;} excluded. */
    IndexedFileAnchor ofCall(ASTNode node) {
        return ofRange(node.getStartPosition(), text.lastIndexOf(')', end(node) - 1) + 1);
    }

    /** The anchor covering a whole node (for example the {@code new X() { ... }} of an anonymous class). */
    IndexedFileAnchor ofNode(ASTNode node) {
        return ofRange(node.getStartPosition(), end(node));
    }

    /** The anchor of the chars {@code startChar} (inclusive) to {@code endChar} (exclusive). */
    IndexedFileAnchor ofRange(int startChar, int endChar) {
        IndexedFileAnchor anchor = new IndexedFileAnchor();
        anchor.setFileName(fileName);
        anchor.setEncoding(ENCODING);
        anchor.setStartPos(bytesBefore[startChar] + 1);
        anchor.setEndPos(bytesBefore[endChar]);
        model.repository().add(anchor);
        return anchor;
    }

    private static int end(ASTNode node) {
        return node.getStartPosition() + node.getLength();
    }

    private int declarationStart(BodyDeclaration declaration) {
        List<?> modifiers = declaration.modifiers();
        if (!modifiers.isEmpty()) {
            return ((ASTNode) modifiers.get(0)).getStartPosition();
        }
        if (declaration.getJavadoc() == null) {
            return declaration.getStartPosition();
        }
        return skipBlanksAndComments(end(declaration.getJavadoc()));
    }

    private int skipBlanksAndComments(int from) {
        int i = from;
        while (i < text.length()) {
            if (Character.isWhitespace(text.charAt(i))) {
                i++;
            } else if (text.startsWith("//", i)) {
                int eol = text.indexOf('\n', i);
                i = eol < 0 ? text.length() : eol + 1;
            } else if (text.startsWith("/*", i)) {
                i = text.indexOf("*/", i + 2) + 2;
            } else {
                break;
            }
        }
        return i;
    }
}
