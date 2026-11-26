package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.SyntaxNode;
import org.project.ui.TreeLayoutEngine;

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

        // TODO 1: Call TreeLayoutEngine.layout(assign)
        // TODO 2: Assert numFive.getY() > assign.getY() (child is strictly below parent)
        // TODO 3: Assert write.getY() == assign.getY() (sibling is on the exact same horizontal row)
        // TODO 4: Assert write.getX() > assign.getX() + TreeLayoutEngine.NODE_WIDTH (no horizontal overlap)
    }
}