package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserStatementTest {

    private static class StatementParser extends TinyParser {
        StatementParser(List<Token> tokens) {
            super(tokens);
        }

        @Override
        public SyntaxNode parseExp() throws ParseException {
            boolean consumedToken = false;
            while (!check(TokenType.THEN)
                    && !check(TokenType.UNTIL)
                    && !check(TokenType.SEMICOLON)
                    && !check(TokenType.ELSE)
                    && !check(TokenType.END)
                    && !check(TokenType.ENDFILE)) {
                advance();
                consumedToken = true;
            }
            if (!consumedToken) {
                throw new ParseException(peek().getLine(), "Expected expression.");
            }
            return new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "stub-exp");
        }
    }

    // Helper: builds a Token list directly so Member 2 can test before Member 1 finishes TokenListReader
    private static Token tok(String val, TokenType type, int line) {
        return new Token(val, type, line, 0);
    }

    @Test
    void chainsSequentialStatementsViaSiblings() throws ParseException {
        List<Token> tokens = List.of(
                tok("read", TokenType.READ, 1),
                tok("x", TokenType.IDENTIFIER, 1),
                tok(";", TokenType.SEMICOLON, 1),
                tok("write", TokenType.WRITE, 2),
                tok("x", TokenType.IDENTIFIER, 2),
                tok("", TokenType.ENDFILE, 3)
        );
        SyntaxNode root = new StatementParser(tokens).parse();

        assertEquals("read (x)", root.getLabel());
        assertEquals(SyntaxNode.Kind.STATEMENT, root.getKind());
        assertNotNull(root.getSibling());
        assertEquals("write", root.getSibling().getLabel());
        assertEquals(1, root.getSibling().getChildren().size());
        assertEquals("stub-exp", root.getSibling().getChildren().get(0).getLabel());
    }

    @Test
    void parsesIfStatementWithOptionalElseBranch() throws ParseException {
        List<Token> tokens = List.of(
                tok("if", TokenType.IF, 1),
                tok("x", TokenType.IDENTIFIER, 1),
                tok("<", TokenType.LESSTHAN, 1),
                tok("0", TokenType.NUMBER, 1),
                tok("then", TokenType.THEN, 1),
                tok("read", TokenType.READ, 2),
                tok("x", TokenType.IDENTIFIER, 2),
                tok("else", TokenType.ELSE, 3),
                tok("write", TokenType.WRITE, 4),
                tok("x", TokenType.IDENTIFIER, 4),
                tok("end", TokenType.END, 5),
                tok("", TokenType.ENDFILE, 6)
        );
        SyntaxNode root = new StatementParser(tokens).parse();

        assertEquals("if", root.getLabel());
        assertEquals(3, root.getChildren().size());
        assertEquals("stub-exp", root.getChildren().get(0).getLabel());
        assertEquals("read (x)", root.getChildren().get(1).getLabel());
        assertEquals("write", root.getChildren().get(2).getLabel());
    }

    @Test
    void rejectsMissingEndAndTrailingTokens() {
        List<Token> missingEndTokens = List.of(
                tok("if", TokenType.IF, 1),
                tok("x", TokenType.IDENTIFIER, 1),
                tok("then", TokenType.THEN, 1),
                tok("read", TokenType.READ, 2),
                tok("x", TokenType.IDENTIFIER, 2),
                tok("", TokenType.ENDFILE, 3)
        );
        List<Token> trailingTokens = List.of(
                tok("read", TokenType.READ, 1),
                tok("x", TokenType.IDENTIFIER, 1),
                tok("end", TokenType.END, 2), // Stray 'end'
                tok("", TokenType.ENDFILE, 3)
        );

        assertThrows(ParseException.class, () -> new StatementParser(missingEndTokens).parse());
        assertThrows(ParseException.class, () -> new StatementParser(trailingTokens).parse());
    }

    @Test
    void parsesRepeatUntilStatement() throws ParseException {
        List<Token> tokens = List.of(
                tok("repeat", TokenType.REPEAT, 1),
                tok("read", TokenType.READ, 2),
                tok("x", TokenType.IDENTIFIER, 2),
                tok("until", TokenType.UNTIL, 3),
                tok("x", TokenType.IDENTIFIER, 3),
                tok("=", TokenType.EQUAL, 3),
                tok("0", TokenType.NUMBER, 3),
                tok("", TokenType.ENDFILE, 4)
        );

        SyntaxNode root = new StatementParser(tokens).parse();

        assertEquals("repeat", root.getLabel());
        assertEquals(2, root.getChildren().size());
        assertEquals("read (x)", root.getChildren().get(0).getLabel());
        assertEquals("stub-exp", root.getChildren().get(1).getLabel());
    }

    @Test
    void parsesAssignmentStatement() throws ParseException {
        List<Token> tokens = List.of(
                tok("x", TokenType.IDENTIFIER, 1),
                tok(":=", TokenType.ASSIGN, 1),
                tok("42", TokenType.NUMBER, 1),
                tok("", TokenType.ENDFILE, 2)
        );

        SyntaxNode root = new StatementParser(tokens).parse();

        assertEquals("assign (x)", root.getLabel());
        assertEquals(SyntaxNode.Kind.STATEMENT, root.getKind());
        assertEquals(1, root.getChildren().size());
        assertEquals("stub-exp", root.getChildren().get(0).getLabel());
    }

    @Test
    void rejectsEmptyTokenStream() {
        assertThrows(ParseException.class, () -> new StatementParser(List.of()).parse());
        assertThrows(ParseException.class, () -> new StatementParser(null).parse());
    }
}
