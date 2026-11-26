package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;
import org.project.parser.TokenListReader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParserExpressionTest {

    // Exact Section IV Factorial Token List from Assignment Specification[cite: 5]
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

    @Test
    void respectsOperatorPrecedenceAndParentheses() throws ParseException {
        // Expression: write (1 + 2) * 3  -> root child should be "op (*)", left child "op (+)", right child "const (3)"
        List<Token> tokens = List.of(
                new Token("write", TokenType.WRITE, 1, 0),
                new Token("(", TokenType.OPENBRACKET, 1, 0),
                new Token("1", TokenType.NUMBER, 1, 0),
                new Token("+", TokenType.PLUS, 1, 0),
                new Token("2", TokenType.NUMBER, 1, 0),
                new Token(")", TokenType.CLOSEDBRACKET, 1, 0),
                new Token("*", TokenType.MULT, 1, 0),
                new Token("3", TokenType.NUMBER, 1, 0),
                new Token("", TokenType.ENDFILE, 2, 0)
        );
        // TODO 1: Parse tokens and inspect root.getChildren().get(0)
        // TODO 2: Assert outer op label is "op (*)" and its left child label is "op (+)"
    }

    @Test
    void parsesCompleteAssignmentFactorialProgram() throws ParseException {
        // TODO 1: List<Token> tokens = TokenListReader.parseLines(FACTORIAL_TOKEN_LIST);
        // TODO 2: SyntaxNode root = new TinyParser(tokens).parse();
        // TODO 3: Verify root is "read (x)", its sibling is "if", and "if" has children "op (<)" and "assign (fact)"[cite: 5]
        // TODO 4: Print root.toIndentedString() to inspect full hierarchy against Figure 3.9[cite: 5]
    }
}