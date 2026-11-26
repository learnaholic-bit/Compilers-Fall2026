package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserStatementTest {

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
        // TODO 1: SyntaxNode root = new TinyParser(tokens).parse();
        // TODO 2: Assert root.getLabel() equals "read (x)" and root.getKind() == SyntaxNode.Kind.STATEMENT
        // TODO 3: Assert root.getSibling() != null and root.getSibling().getLabel() equals "write"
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
        // TODO 1: Parse tokens and assert root.getLabel() equals "if"
        // TODO 2: Assert root.getChildren().size() == 3 (condition, then-branch, else-branch)
    }

    @Test
    void rejectsMissingEndOrTrailingTokens() {
        List<Token> trailingTokens = List.of(
                tok("read", TokenType.READ, 1),
                tok("x", TokenType.IDENTIFIER, 1),
                tok("end", TokenType.END, 2), // Stray 'end'
                tok("", TokenType.ENDFILE, 3)
        );
        // TODO: Assert assertThrows(ParseException.class, () -> new TinyParser(trailingTokens).parse())
    }
}