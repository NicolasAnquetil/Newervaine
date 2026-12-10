package newervaine.model;

import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.BodyDeclaration;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.moosetechnology.model.famix.famixjavaentities.IndexedFileAnchor;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Purpose: builds the {@link IndexedFileAnchor}s of one source file (docs/entities/IndexedFileAnchor.md).
 * JDT positions are char offsets in the text; an anchor holds UTF-8 byte positions, counted from 1, with
 * {@code endPos} the last byte of the element (inclusive).
 * Collaborators: {@link FamixModel} (the anchors are added to its repository), {@link ModelBuilder} creates
 * one per compilation unit, the AST visitors use it.
 * Invariants: {@code fileName} is the path relative to the project root, with {@code /}
 * separators; {@code encoding} is always {@code UTF-8}; the text is the file as JDT parsed it, into {@code unit}
 * (its line numbers). One lives while its unit is visited: what waits for the end of the run keeps a
 * {@link Position}, never this object.
 * Main API: {@link #lineCount(IndexedFileAnchor)} (the lines of the text of an anchor of this file),
 * {@link #ofDeclaration(BodyDeclaration)} (first modifier or annotation to the closing brace,
 * Javadoc excluded), {@link #ofDeclarator}, {@link #ofSpan}, {@link #ofNode(ASTNode)}, {@link #ofRange(int, int)};
 * {@link #positionOf(ASTNode)}, {@link #positionOf(int, int)}, {@link #callPositionOf(ASTNode)} for an anchor made
 * later, from a {@link Position} that does not keep this object.
 */
final class SourceAnchors {

    static final String ENCODING = "UTF-8";

    private final FamixModel model;
    private final String fileName;
    private final String text;
    /** The unit parsed from the text: its line numbers. */
    private final CompilationUnit unit;
    /** {@code bytesBefore[i]}: number of UTF-8 bytes of the {@code i} first chars of the text. */
    private final int[] bytesBefore;
    /** The chars {start, end} (end exclusive) of each anchor made here, to count its lines. */
    private final Map<IndexedFileAnchor, int[]> ranges = new IdentityHashMap<>();

    SourceAnchors(FamixModel model, String fileName, String text, CompilationUnit unit) {
        this.model = model;
        this.fileName = fileName;
        this.text = text;
        this.unit = unit;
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

    /** The number of chars of the source text. */
    int textLength() {
        return text.length();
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

    /**
     * Where an element is in its file, in the terms of its anchor (byte positions), and its line (to report a
     * problem). A value: it keeps neither the text nor the AST, so it can wait for the end of the run; the anchor is
     * made, and added to the repository, by {@link #anchor(FamixModel)}. Its lines are not counted
     * ({@link #lineCount} is for the anchors of declarations).
     */
    record Position(String fileName, int startPos, int endPos, int line) {

        IndexedFileAnchor anchor(FamixModel model) {
            IndexedFileAnchor anchor = new IndexedFileAnchor();
            anchor.setFileName(fileName);
            anchor.setEncoding(ENCODING);
            anchor.setStartPos(startPos);
            anchor.setEndPos(endPos);
            model.repository().add(anchor);
            return anchor;
        }
    }

    /** The position of a whole node, as {@link #ofNode(ASTNode)}. */
    Position positionOf(ASTNode node) {
        return positionOf(node.getStartPosition(), end(node));
    }

    /** The position of a call statement, as {@link #ofCall(ASTNode)}. */
    Position callPositionOf(ASTNode node) {
        return positionOf(node.getStartPosition(), text.lastIndexOf(')', end(node) - 1) + 1);
    }

    /** The position of the chars {@code startChar} (inclusive) to {@code endChar} (exclusive), as {@link #ofRange}. */
    Position positionOf(int startChar, int endChar) {
        return new Position(fileName, bytesBefore[startChar] + 1, bytesBefore[endChar], unit.getLineNumber(startChar));
    }

    /** The anchor of the chars {@code startChar} (inclusive) to {@code endChar} (exclusive). */
    IndexedFileAnchor ofRange(int startChar, int endChar) {
        IndexedFileAnchor anchor = new IndexedFileAnchor();
        anchor.setFileName(fileName);
        anchor.setEncoding(ENCODING);
        anchor.setStartPos(bytesBefore[startChar] + 1);
        anchor.setEndPos(bytesBefore[endChar]);
        model.repository().add(anchor);
        ranges.put(anchor, new int[] {startChar, endChar});
        return anchor;
    }

    /**
     * The number of lines of the text of an anchor made by this object, blank lines included: its line breaks
     * ({@code \n}, {@code \r\n} or a lone {@code \r}) plus one, the last line counted even without a line
     * break at its end; a text that ends with a line break does not count an empty last line.
     */
    int lineCount(IndexedFileAnchor anchor) {
        int[] range = ranges.get(anchor);
        int lines = 1;
        for (int i = range[0]; i < range[1]; i++) {
            char c = text.charAt(i);
            boolean lineBreak = c == '\n' || (c == '\r' && !(i + 1 < range[1] && text.charAt(i + 1) == '\n'));
            if (lineBreak && i + 1 < range[1]) {
                lines++;
            }
        }
        return lines;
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
