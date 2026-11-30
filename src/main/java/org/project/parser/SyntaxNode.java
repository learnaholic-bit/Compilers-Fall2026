package org.project.parser;

import java.util.ArrayList;
import java.util.List;

public class SyntaxNode {
    public enum Kind {
        STATEMENT, // Drawn as rectangle: if, repeat, assign (x), read (x), write
        EXPRESSION // Drawn as oval: op (+), const (0), id (x)
    }

    private final Kind kind;
    private final String label;
    private final List<SyntaxNode> children = new ArrayList<>();
    private SyntaxNode sibling; // Next statement in a stmt-sequence (horizontal link)

    // Layout coordinates computed by TreeLayoutEngine
    private double x;
    private double y;
    private double subtreeWidth;

    public SyntaxNode(Kind kind, String label) {
        this.kind = kind;
        this.label = label;
    }

    public void addChild(SyntaxNode child) {
        if (child != null) {
            this.children.add(child);
        }
    }

    public void setSibling(SyntaxNode sibling) {
        this.sibling = sibling;
    }

    /**
     * Console/text fallback representation of the syntax tree.
     * Prints this node, indents children by +2 spaces, and prints siblings at the
     * same indent.
     */
    public String toIndentedString() {
        StringBuilder sb = new StringBuilder();
        buildIndentedString(sb, 0);
        return sb.toString();
    }

    private void buildIndentedString(StringBuilder sb, int indent) {
        sb.append(" ".repeat(indent))
                .append('[')
                .append(kind)
                .append("] ")
                .append(label)
                .append('\n');

        for (SyntaxNode child : children) {
            child.buildIndentedString(sb, indent + 2);
        }

        if (sibling != null) {
            sibling.buildIndentedString(sb, indent);
        }
    }

    // --- Getters & Setters ---
    public Kind getKind() {
        return kind;
    }

    public String getLabel() {
        return label;
    }

    public List<SyntaxNode> getChildren() {
        return children;
    }

    public SyntaxNode getSibling() {
        return sibling;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getSubtreeWidth() {
        return subtreeWidth;
    }

    public void setSubtreeWidth(double subtreeWidth) {
        this.subtreeWidth = subtreeWidth;
    }
}