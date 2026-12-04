package org.project;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.project.parser.SyntaxNode;
import org.project.ui.TreeCanvasPanel;
import org.project.ui.TreeLayoutEngine;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TreeLayoutTest {

    @Test
    void placesChildrenBelowParentAndSiblingsToTheRight() {
        // Manually construct a small tree so Member 4 can test layout before TinyParser is finished:
        // [assign (x)] ---> [write]
        //      |               |
        //  [const (5)]      [id (x)]
        SyntaxNode assign = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (x)");
        SyntaxNode numFive = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (5)");
        assign.addChild(numFive);

        SyntaxNode write = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");
        SyntaxNode idX = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (x)");
        write.addChild(idX);

        assign.setSibling(write);

        TreeLayoutEngine.layout(assign);

        assertTrue(numFive.getY() > assign.getY());
        assertEquals(assign.getY(), write.getY());
        assertTrue(write.getX() > assign.getX() + TreeLayoutEngine.NODE_WIDTH);
    }

    @Test
    void ifThenSiblingChainDoesNotOverlapElseBranch() {
        SyntaxNode ifNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "if");
        SyntaxNode cond = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "op (<)");

        SyntaxNode then1 = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (x)");
        then1.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (1)"));
        SyntaxNode then2 = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (y)");
        then2.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (2)"));
        SyntaxNode then3 = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");
        then3.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (x)"));
        then1.setSibling(then2);
        then2.setSibling(then3);

        SyntaxNode else1 = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");

        ifNode.addChild(cond);
        ifNode.addChild(then1);
        ifNode.addChild(else1);

        TreeLayoutEngine.layout(ifNode);

        double halfW = TreeLayoutEngine.NODE_WIDTH / 2.0;
        double elseLeft = else1.getX() - halfW;

        assertTrue(cond.getX() + halfW < then1.getX() - halfW);
        assertEquals(then1.getY(), then2.getY());
        assertEquals(then2.getY(), then3.getY());

        SyntaxNode[] thenNodes = {
                then1, then1.getChildren().get(0),
                then2, then2.getChildren().get(0),
                then3, then3.getChildren().get(0)
        };
        for (SyntaxNode n : thenNodes) {
            assertTrue(n.getX() + halfW < elseLeft,
                    "Then-branch node '" + n.getLabel() + "' overlaps else-branch");
        }
    }

    @Test
    void canvasPanelFitsPaintsAndExportsPng(@TempDir Path tempDir) throws IOException {
        SyntaxNode assign = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (x)");
        assign.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (5)"));
        SyntaxNode write = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");
        write.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (x)"));
        assign.setSibling(write);

        TreeCanvasPanel panel = new TreeCanvasPanel();
        panel.setSize(800, 600);
        panel.setRoot(assign);
        panel.fitToView();
        panel.resetView();

        BufferedImage img = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            panel.paint(g);
        } finally {
            g.dispose();
        }

        boolean hasNonWhitePixel = false;
        for (int y = 0; y < img.getHeight() && !hasNonWhitePixel; y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) & 0x00FFFFFF) != 0x00FFFFFF) {
                    hasNonWhitePixel = true;
                    break;
                }
            }
        }
        assertTrue(hasNonWhitePixel, "Canvas paint should render non-white pixels");

        File out = tempDir.resolve("tree.png").toFile();
        panel.exportToPng(out);
        assertTrue(out.exists());
        assertTrue(out.length() > 0);

        BufferedImage readBack = ImageIO.read(out);
        assertNotNull(readBack);
        assertTrue(readBack.getWidth() > 0);
        assertTrue(readBack.getHeight() > 0);
    }
}