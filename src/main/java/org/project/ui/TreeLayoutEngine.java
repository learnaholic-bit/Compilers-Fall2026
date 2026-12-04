package org.project.ui;

import org.project.parser.SyntaxNode;

import java.util.List;

public class TreeLayoutEngine {
    public static final double NODE_WIDTH = 96.0;
    public static final double NODE_HEIGHT = 40.0;
    public static final double H_GAP = 28.0;
    public static final double SIBLING_GAP = 36.0;
    public static final double V_GAP = 85.0;

    public static void layout(SyntaxNode root) {
        if (root == null) return;
        computeSubtreeWidth(root);
        assignCoordinates(root, 40.0, 40.0);
    }

    /**
     * Pass 1 (Bottom-Up): Computes total horizontal width required by this node,
     * its children, and its right sibling chain.
     */
    private static double computeSubtreeWidth(SyntaxNode node) {
        if (node == null) return 0;

        List<SyntaxNode> children = node.getChildren();
        double childrenWidth = 0;
        for (SyntaxNode child : children) {
            childrenWidth += computeSubtreeWidth(child);
        }
        if (!children.isEmpty()) {
            childrenWidth += H_GAP * (children.size() - 1);
        }

        double ownBlockWidth = Math.max(NODE_WIDTH, childrenWidth);
        node.setSubtreeWidth(ownBlockWidth);

        if (node.getSibling() != null) {
            return ownBlockWidth + SIBLING_GAP + computeSubtreeWidth(node.getSibling());
        }
        return ownBlockWidth;
    }

    private static double chainWidth(SyntaxNode node) {
        double width = 0;
        for (SyntaxNode cur = node; cur != null; cur = cur.getSibling()) {
            width += cur.getSubtreeWidth();
            if (cur.getSibling() != null) {
                width += SIBLING_GAP;
            }
        }
        return width;
    }

    /**
     * Pass 2 (Top-Down): Places node centered above its children at y,
     * then places its sibling to the right at the same y level.
     */
    private static void assignCoordinates(SyntaxNode node, double startX, double y) {
        if (node == null) return;

        node.setX(startX + node.getSubtreeWidth() / 2.0);
        node.setY(y);

        List<SyntaxNode> children = node.getChildren();
        if (!children.isEmpty()) {
            double span = 0;
            for (SyntaxNode child : children) {
                span += chainWidth(child);
            }
            span += H_GAP * (children.size() - 1);

            double childX = startX + (node.getSubtreeWidth() - span) / 2.0;
            for (SyntaxNode child : children) {
                assignCoordinates(child, childX, y + V_GAP);
                childX += chainWidth(child) + H_GAP;
            }
        }

        if (node.getSibling() != null) {
            assignCoordinates(node.getSibling(), startX + node.getSubtreeWidth() + SIBLING_GAP, y);
        }
    }
}