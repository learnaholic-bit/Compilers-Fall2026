package org.project.ui;

import org.project.parser.SyntaxNode;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TreeCanvasPanel extends JPanel {
    private static final double MIN_ZOOM = 0.1;
    private static final double MAX_ZOOM = 5.0;
    private static final Color STATEMENT_FILL = new Color(219, 234, 254);
    private static final Color EXPRESSION_FILL = new Color(254, 249, 195);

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
        MouseAdapter dragAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastDragPoint = e.getPoint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point current = e.getPoint();
                if (lastDragPoint != null) {
                    offsetX += current.x - lastDragPoint.x;
                    offsetY += current.y - lastDragPoint.y;
                    repaint();
                }
                lastDragPoint = current;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastDragPoint = null;
            }
        };
        addMouseListener(dragAdapter);
        addMouseMotionListener(dragAdapter);
        addMouseWheelListener((MouseWheelEvent e) -> {
            if (e.getWheelRotation() < 0) {
                zoom = clampZoom(zoom * 1.1);
            } else {
                zoom = clampZoom(zoom / 1.1);
            }
            repaint();
        });
    }

    private static double clampZoom(double value) {
        return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, value));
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

    public void fitToView() {
        if (root == null || getWidth() <= 0 || getHeight() <= 0) return;
        Rectangle2D b = computeTreeBounds();
        if (b == null) return;

        double pad = 20.0;
        double w = getWidth();
        double h = getHeight();
        zoom = clampZoom(Math.min(w / (b.getWidth() + 2 * pad), h / (b.getHeight() + 2 * pad)));
        offsetX = (w - b.getWidth() * zoom) / 2.0 - b.getMinX() * zoom;
        offsetY = (h - b.getHeight() * zoom) / 2.0 - b.getMinY() * zoom;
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

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(1.5f));

        for (SyntaxNode child : node.getChildren()) {
            g2.draw(new Line2D.Double(node.getX(), node.getY(), child.getX(), child.getY()));
            drawEdges(g2, child);
        }

        SyntaxNode sibling = node.getSibling();
        if (sibling != null) {
            g2.draw(new Line2D.Double(node.getX(), node.getY(), sibling.getX(), sibling.getY()));
            drawEdges(g2, sibling);
        }
    }

    private void drawNodes(Graphics2D g2, SyntaxNode node) {
        if (node == null) return;

        double w = TreeLayoutEngine.NODE_WIDTH;
        double h = TreeLayoutEngine.NODE_HEIGHT;
        double x = node.getX() - w / 2.0;
        double y = node.getY() - h / 2.0;

        Shape shape;
        if (node.getKind() == SyntaxNode.Kind.STATEMENT) {
            shape = new Rectangle2D.Double(x, y, w, h);
            g2.setColor(STATEMENT_FILL);
        } else {
            shape = new Ellipse2D.Double(x, y, w, h);
            g2.setColor(EXPRESSION_FILL);
        }
        g2.fill(shape);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(shape);

        String label = node.getLabel() != null ? node.getLabel() : "";
        FontMetrics fm = g2.getFontMetrics();
        float tx = (float) (node.getX() - fm.stringWidth(label) / 2.0);
        float ty = (float) (node.getY() + (fm.getAscent() - fm.getDescent()) / 2.0);
        g2.drawString(label, tx, ty);

        for (SyntaxNode child : node.getChildren()) {
            drawNodes(g2, child);
        }
        if (node.getSibling() != null) {
            drawNodes(g2, node.getSibling());
        }
    }

    private Rectangle2D computeTreeBounds() {
        if (root == null) return null;
        double[] minMax = {
                Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY
        };
        accumulateBounds(root, minMax);
        if (Double.isInfinite(minMax[0])) return null;
        return new Rectangle2D.Double(minMax[0], minMax[1], minMax[2] - minMax[0], minMax[3] - minMax[1]);
    }

    private static void accumulateBounds(SyntaxNode node, double[] minMax) {
        if (node == null) return;
        double halfW = TreeLayoutEngine.NODE_WIDTH / 2.0;
        double halfH = TreeLayoutEngine.NODE_HEIGHT / 2.0;
        minMax[0] = Math.min(minMax[0], node.getX() - halfW);
        minMax[1] = Math.min(minMax[1], node.getY() - halfH);
        minMax[2] = Math.max(minMax[2], node.getX() + halfW);
        minMax[3] = Math.max(minMax[3], node.getY() + halfH);

        for (SyntaxNode child : node.getChildren()) {
            accumulateBounds(child, minMax);
        }
        if (node.getSibling() != null) {
            accumulateBounds(node.getSibling(), minMax);
        }
    }

    /**
     * Exports the current tree view as a PNG image for project report snapshots.
     */
    public void exportToPng(File file) throws IOException {
        if (file == null) {
            throw new IOException("Target PNG file must not be null");
        }
        double pad = 20.0;
        Rectangle2D b = computeTreeBounds();
        int w = (b == null) ? Math.max(1, getWidth()) : Math.max(1, (int) Math.ceil(b.getWidth() + 2 * pad));
        int h = (b == null) ? Math.max(1, getHeight()) : Math.max(1, (int) Math.ceil(b.getHeight() + 2 * pad));

        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        try {
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (b != null) {
                g2.translate(pad - b.getMinX(), pad - b.getMinY());
                drawEdges(g2, root);
                drawNodes(g2, root);
            }
        } finally {
            g2.dispose();
        }

        if (!ImageIO.write(image, "png", file)) {
            throw new IOException("No PNG writer available");
        }
    }
}