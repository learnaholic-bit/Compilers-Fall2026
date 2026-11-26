package org.project.ui;

import org.project.parser.SyntaxNode;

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

        // TODO 1: Recursively compute width of all children:
        //         childrenWidth = sum(computeSubtreeWidth(child)) + H_GAP * (children.size() - 1)
        // TODO 2: ownBlockWidth = Math.max(NODE_WIDTH, childrenWidth)
        // TODO 3: Store ownBlockWidth on node via node.setSubtreeWidth(ownBlockWidth)
        // TODO 4: If node.getSibling() != null, return ownBlockWidth + SIBLING_GAP + computeSubtreeWidth(node.getSibling())
        //         Else return ownBlockWidth
        throw new UnsupportedOperationException("TODO: Implement computeSubtreeWidth");
    }

    /**
     * Pass 2 (Top-Down): Places node centered above its children at y,
     * then places its sibling to the right at the same y level.
     */
    private static void assignCoordinates(SyntaxNode node, double startX, double y) {
        if (node == null) return;

        // TODO 1: Set node.setX(startX + node.getSubtreeWidth() / 2.0) and node.setY(y)
        // TODO 2: Center children span beneath node at (y + V_GAP) and recursively call assignCoordinates for each child
        // TODO 3: If node.getSibling() != null:
        //         Call assignCoordinates(node.getSibling(), startX + node.getSubtreeWidth() + SIBLING_GAP, y)
    }
}