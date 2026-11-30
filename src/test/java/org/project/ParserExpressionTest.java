package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;
import org.project.parser.TokenListReader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ParserExpressionTest {

    // Exact Section IV Factorial Token List from Assignment Specification
    public static final String FACTORIAL_TOKEN_LIST = """
            read, READ
            x, IDENTIFIER
            ;, SEMICOLON
            if, IF
            0, NUMBER
            <, LESSTHAN
            x, IDENTIFIER
            then, THEN
            fact, IDENTIFIER
            :=, ASSIGN
            1, NUMBER
            ;, SEMICOLON
            repeat, REPEAT
            fact, IDENTIFIER
            :=, ASSIGN
            fact, IDENTIFIER
            *, MULT
            x, IDENTIFIER
            ;, SEMICOLON
            x, IDENTIFIER
            :=, ASSIGN
            x, IDENTIFIER
            -, MINUS
            1, NUMBER
            until, UNTIL
            x, IDENTIFIER
            =, EQUAL
            0, NUMBER
            ;, SEMICOLON
            write, WRITE
            fact, IDENTIFIER
            end, END
            """;

    // ─── Helper: build a token list ending with ENDFILE ────────────────────
    private static List<Token> exprTokens(Token... tokens) {
        var list = new java.util.ArrayList<>(List.of(tokens));
        list.add(new Token("", TokenType.ENDFILE, 99, 0));
        return list;
    }

    private static Token tok(String value, TokenType type) {
        return new Token(value, type, 1, 0);
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 1. Precedence & Parentheses:  (1 + 2) * 3
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void respectsOperatorPrecedenceAndParentheses() throws ParseException {
        // (1 + 2) * 3  →  op (*) with left = op (+), right = const (3)
        List<Token> tokens = exprTokens(
                tok("(", TokenType.OPENBRACKET),
                tok("1", TokenType.NUMBER),
                tok("+", TokenType.PLUS),
                tok("2", TokenType.NUMBER),
                tok(")", TokenType.CLOSEDBRACKET),
                tok("*", TokenType.MULT),
                tok("3", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (*)", root.getLabel());
        assertEquals(SyntaxNode.Kind.EXPRESSION, root.getKind());
        assertEquals(2, root.getChildren().size());

        SyntaxNode left = root.getChildren().get(0);
        assertEquals("op (+)", left.getLabel());
        assertEquals("const (1)", left.getChildren().get(0).getLabel());
        assertEquals("const (2)", left.getChildren().get(1).getLabel());

        SyntaxNode right = root.getChildren().get(1);
        assertEquals("const (3)", right.getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 2. Left-Associativity:  10 - 3 - 2
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void leftAssociativeSubtraction() throws ParseException {
        // 10 - 3 - 2  →  outer op (-) { left = op (-) { 10, 3 }, right = 2 }
        List<Token> tokens = exprTokens(
                tok("10", TokenType.NUMBER),
                tok("-", TokenType.MINUS),
                tok("3", TokenType.NUMBER),
                tok("-", TokenType.MINUS),
                tok("2", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (-)", root.getLabel());
        assertEquals(2, root.getChildren().size());

        // right child is const (2)
        assertEquals("const (2)", root.getChildren().get(1).getLabel());

        // left child is inner op (-)
        SyntaxNode inner = root.getChildren().get(0);
        assertEquals("op (-)", inner.getLabel());
        assertEquals("const (10)", inner.getChildren().get(0).getLabel());
        assertEquals("const (3)", inner.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 3. Left-Associativity for multiplication:  2 * 3 * 4
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void leftAssociativeMultiplication() throws ParseException {
        // 2 * 3 * 4  →  outer op (*) { left = op (*) { 2, 3 }, right = 4 }
        List<Token> tokens = exprTokens(
                tok("2", TokenType.NUMBER),
                tok("*", TokenType.MULT),
                tok("3", TokenType.NUMBER),
                tok("*", TokenType.MULT),
                tok("4", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (*)", root.getLabel());
        SyntaxNode leftMul = root.getChildren().get(0);
        assertEquals("op (*)", leftMul.getLabel());
        assertEquals("const (2)", leftMul.getChildren().get(0).getLabel());
        assertEquals("const (3)", leftMul.getChildren().get(1).getLabel());
        assertEquals("const (4)", root.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 4. Comparison operators:  x + 1 < y * 2
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesComparisonWithLessThan() throws ParseException {
        // x + 1 < y * 2  →  op (<) { op (+) { id(x), const(1) }, op (*) { id(y), const(2) } }
        List<Token> tokens = exprTokens(
                tok("x", TokenType.IDENTIFIER),
                tok("+", TokenType.PLUS),
                tok("1", TokenType.NUMBER),
                tok("<", TokenType.LESSTHAN),
                tok("y", TokenType.IDENTIFIER),
                tok("*", TokenType.MULT),
                tok("2", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (<)", root.getLabel());
        assertEquals(2, root.getChildren().size());

        SyntaxNode left = root.getChildren().get(0);
        assertEquals("op (+)", left.getLabel());
        assertEquals("id (x)", left.getChildren().get(0).getLabel());
        assertEquals("const (1)", left.getChildren().get(1).getLabel());

        SyntaxNode right = root.getChildren().get(1);
        assertEquals("op (*)", right.getLabel());
        assertEquals("id (y)", right.getChildren().get(0).getLabel());
        assertEquals("const (2)", right.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 5. Equality comparison:  a = b
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesEqualityComparison() throws ParseException {
        List<Token> tokens = exprTokens(
                tok("a", TokenType.IDENTIFIER),
                tok("=", TokenType.EQUAL),
                tok("b", TokenType.IDENTIFIER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (=)", root.getLabel());
        assertEquals("id (a)", root.getChildren().get(0).getLabel());
        assertEquals("id (b)", root.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 6. Simple atoms: single NUMBER and single IDENTIFIER
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesSingleNumber() throws ParseException {
        List<Token> tokens = exprTokens(tok("42", TokenType.NUMBER));
        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("const (42)", root.getLabel());
        assertEquals(SyntaxNode.Kind.EXPRESSION, root.getKind());
        assertTrue(root.getChildren().isEmpty());
    }

    @Test
    void parsesSingleIdentifier() throws ParseException {
        List<Token> tokens = exprTokens(tok("x", TokenType.IDENTIFIER));
        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("id (x)", root.getLabel());
        assertEquals(SyntaxNode.Kind.EXPRESSION, root.getKind());
        assertTrue(root.getChildren().isEmpty());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 7. Division:  6 / 3
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesDivision() throws ParseException {
        List<Token> tokens = exprTokens(
                tok("6", TokenType.NUMBER),
                tok("/", TokenType.DIV),
                tok("3", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (/)", root.getLabel());
        assertEquals("const (6)", root.getChildren().get(0).getLabel());
        assertEquals("const (3)", root.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 8. Mixed precedence without parentheses:  1 + 2 * 3
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void respectsPrecedenceWithoutParentheses() throws ParseException {
        // 1 + 2 * 3  →  op (+) { const(1), op(*) { const(2), const(3) } }
        List<Token> tokens = exprTokens(
                tok("1", TokenType.NUMBER),
                tok("+", TokenType.PLUS),
                tok("2", TokenType.NUMBER),
                tok("*", TokenType.MULT),
                tok("3", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        assertEquals("op (+)", root.getLabel());
        assertEquals("const (1)", root.getChildren().get(0).getLabel());

        SyntaxNode rightMul = root.getChildren().get(1);
        assertEquals("op (*)", rightMul.getLabel());
        assertEquals("const (2)", rightMul.getChildren().get(0).getLabel());
        assertEquals("const (3)", rightMul.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 9. Nested parentheses:  ((5))
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesNestedParentheses() throws ParseException {
        List<Token> tokens = exprTokens(
                tok("(", TokenType.OPENBRACKET),
                tok("(", TokenType.OPENBRACKET),
                tok("5", TokenType.NUMBER),
                tok(")", TokenType.CLOSEDBRACKET),
                tok(")", TokenType.CLOSEDBRACKET)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();
        // Parentheses produce no AST node — just the inner const
        assertEquals("const (5)", root.getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 10. Syntax error: unclosed parenthesis
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void throwsOnUnclosedParenthesis() {
        List<Token> tokens = exprTokens(
                tok("(", TokenType.OPENBRACKET),
                tok("1", TokenType.NUMBER),
                tok("+", TokenType.PLUS),
                tok("2", TokenType.NUMBER)
                // missing ')'
        );

        ParseException ex = assertThrows(ParseException.class, () ->
                new TinyParser(tokens).parseExp());
        assertTrue(ex.getMessage().contains("Expected CLOSEDBRACKET"));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 11. Syntax error: missing operand after '+'
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void throwsOnMissingOperandAfterPlus() {
        // "1 + " followed by ENDFILE → parseFactor should complain
        List<Token> tokens = List.of(
                tok("1", TokenType.NUMBER),
                tok("+", TokenType.PLUS),
                new Token("", TokenType.ENDFILE, 1, 0)
        );

        ParseException ex = assertThrows(ParseException.class, () ->
                new TinyParser(tokens).parseExp());
        assertTrue(ex.getMessage().contains("Expected factor"));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 12. Syntax error: unexpected token at start (e.g., SEMICOLON)
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void throwsOnUnexpectedTokenAtStart() {
        List<Token> tokens = List.of(
                tok(";", TokenType.SEMICOLON),
                new Token("", TokenType.ENDFILE, 1, 0)
        );

        ParseException ex = assertThrows(ParseException.class, () ->
                new TinyParser(tokens).parseExp());
        assertTrue(ex.getMessage().contains("Expected factor"));
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 13. Complex multi-operator expression:  (a + b) * c / 2 < d - 5
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesComplexCombinedExpression() throws ParseException {
        // (a + b) * c / 2 < d - 5
        List<Token> tokens = exprTokens(
                tok("(", TokenType.OPENBRACKET),
                tok("a", TokenType.IDENTIFIER),
                tok("+", TokenType.PLUS),
                tok("b", TokenType.IDENTIFIER),
                tok(")", TokenType.CLOSEDBRACKET),
                tok("*", TokenType.MULT),
                tok("c", TokenType.IDENTIFIER),
                tok("/", TokenType.DIV),
                tok("2", TokenType.NUMBER),
                tok("<", TokenType.LESSTHAN),
                tok("d", TokenType.IDENTIFIER),
                tok("-", TokenType.MINUS),
                tok("5", TokenType.NUMBER)
        );

        SyntaxNode root = new TinyParser(tokens).parseExp();

        // Top level: op (<)
        assertEquals("op (<)", root.getLabel());
        assertEquals(2, root.getChildren().size());

        // Left of <: op (/) { op(*) { op(+) { a, b }, c }, 2 }
        SyntaxNode divNode = root.getChildren().get(0);
        assertEquals("op (/)", divNode.getLabel());
        assertEquals("const (2)", divNode.getChildren().get(1).getLabel());

        SyntaxNode mulNode = divNode.getChildren().get(0);
        assertEquals("op (*)", mulNode.getLabel());
        assertEquals("id (c)", mulNode.getChildren().get(1).getLabel());

        SyntaxNode addNode = mulNode.getChildren().get(0);
        assertEquals("op (+)", addNode.getLabel());
        assertEquals("id (a)", addNode.getChildren().get(0).getLabel());
        assertEquals("id (b)", addNode.getChildren().get(1).getLabel());

        // Right of <: op (-) { id (d), const (5) }
        SyntaxNode subNode = root.getChildren().get(1);
        assertEquals("op (-)", subNode.getLabel());
        assertEquals("id (d)", subNode.getChildren().get(0).getLabel());
        assertEquals("const (5)", subNode.getChildren().get(1).getLabel());
    }

    // ═══════════════════════════════════════════════════════════════════════
    // 14. Full Factorial program (post-merge verification — requires all
    //     members' code to be integrated)
    // ═══════════════════════════════════════════════════════════════════════
    @Test
    void parsesCompleteAssignmentFactorialProgram() throws ParseException {
        List<Token> tokens = TokenListReader.parseLines(FACTORIAL_TOKEN_LIST);

        // Gracefully skip if Member 2's statement parsing is not yet implemented
        try {
            SyntaxNode root = new TinyParser(tokens).parse();

            // root is "read (x)"
            assertEquals("read (x)", root.getLabel());
            assertEquals(SyntaxNode.Kind.STATEMENT, root.getKind());

            // sibling of root is "if"
            SyntaxNode ifNode = root.getSibling();
            assertNotNull(ifNode);
            assertEquals("if", ifNode.getLabel());
            assertEquals(SyntaxNode.Kind.STATEMENT, ifNode.getKind());

            // "if" child 0 is condition "op (<)"
            SyntaxNode cond = ifNode.getChildren().get(0);
            assertEquals("op (<)", cond.getLabel());

            // "if" child 1 is then-branch, starting with "assign (fact)"
            SyntaxNode thenBranch = ifNode.getChildren().get(1);
            assertEquals("assign (fact)", thenBranch.getLabel());

            // Print the full tree for visual inspection against Figure 3.9
            System.out.println(root.toIndentedString());
        } catch (UnsupportedOperationException e) {
            // Member 2's statement methods not yet implemented — skip gracefully
            assumeTrue(false, "Skipped: requires Member 2's statement parsing (post-merge test). " + e.getMessage());
        }
    }
}
