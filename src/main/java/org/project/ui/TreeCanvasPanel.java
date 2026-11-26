package org.project.ui;

import org.project.parser.SyntaxNode;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TreeCanvasPanel extends JPanel {
    private SyntaxNode root;
    private double offsetX = 0;
    private double offsetY = 0;
    private double zoom = 1.0;
    private Point lastDragPoint;

    public TreeCanvasPanel() {
        setBackground(Color.WHITE);
        initMouseControls();
    }

    private void initMouseControls() {
        // TODO 1: Add MouseAdapter (mousePressed + mouseDragged) to update offsetX, offsetY and call repaint()
        // TODO 2: Add MouseWheelListener to adjust zoom (e.g., *= 1.1 or /= 1.1) and call repaint()
    }

    public void setRoot(SyntaxNode root) {
        this.root = root;
        TreeLayoutEngine.layout(root);
        resetView();
    }

    public void resetView() {
        this.offsetX = 0;
        this.offsetY = 0;
        this.zoom = 1.0;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (root == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(offsetX, offsetY);
        g2.scale(zoom, zoom);

        drawEdges(g2, root);
        drawNodes(g2, root);
        g2.dispose();
    }

    private void drawEdges(Graphics2D g2, SyntaxNode node) {
        if (node == null) return;
        // TODO 1: Draw lines from (node.getX(), node.getY()) to each child's (x, y)
        // TODO 2: If node.getSibling() != null, draw horizontal line to sibling's (x, y)
        // TODO 3: Recursively call drawEdges for all children and sibling
    }

    private void drawNodes(Graphics2D g2, SyntaxNode node) {
        if (node == null) return;
        // TODO 1: Calculate bounding box centered at (node.getX(), node.getY()) using NODE_WIDTH and NODE_HEIGHT
        // TODO 2: If node.getKind() == SyntaxNode.Kind.STATEMENT -> fill & draw Rectangle2D
        //         Else (EXPRESSION) -> fill & draw Ellipse2D
        // TODO 3: Draw node.getLabel() centered inside the shape using FontMetrics
        // TODO 4: Recursively call drawNodes for all children and sibling
    }

    /**
     * Exports the current tree view as a PNG image for project report snapshots[cite: 6].
     */
    public void exportToPng(File file) throws IOException {
        // TODO: Create BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB),
        //       call paint(image.getGraphics()), and save with ImageIO.write(image, "png", file)
    }
}