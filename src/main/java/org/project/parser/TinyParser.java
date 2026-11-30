package org.project.parser;

import org.project.Token;
import org.project.TokenType;

import java.util.List;

public class TinyParser {
    private final List<Token> tokens;
    private int pos = 0;

    public TinyParser(List<Token> tokens) {
        this.tokens = tokens == null || tokens.isEmpty()
                ? List.of(new Token("", TokenType.ENDFILE, 1, 0))
                : tokens;
    }

    /**
     * Entry point: parses the full TINY program and ensures no trailing tokens remain.
     */
    public SyntaxNode parse() throws ParseException {
        return parseProgram();
    }

    // --- EBNF Grammar Rules ---

    // program -> stmt-sequence
    private SyntaxNode parseProgram() throws ParseException {
        SyntaxNode root = parseStmtSequence();
        match(TokenType.ENDFILE);
        return root;
    }

    // stmt-sequence -> statement { ';' statement }
    private SyntaxNode parseStmtSequence() throws ParseException {
        SyntaxNode head = parseStatement();
        SyntaxNode tail = head;
        while (check(TokenType.SEMICOLON)) {
            advance();
            SyntaxNode next = parseStatement();
            tail.setSibling(next);
            tail = next;
        }
        return head;
    }

    // statement -> if-stmt | repeat-stmt | assign-stmt | read-stmt | write-stmt
    private SyntaxNode parseStatement() throws ParseException {
        return switch (peek().getType()) {
            case IF -> parseIfStmt();
            case REPEAT -> parseRepeatStmt();
            case IDENTIFIER -> parseAssignStmt();
            case READ -> parseReadStmt();
            case WRITE -> parseWriteStmt();
            default -> throw new ParseException(
                    peek().getLine(),
                    "Unexpected token '" + peek().getValue() + "'"
            );
        };
    }

    // if-stmt -> 'if' exp 'then' stmt-sequence [ 'else' stmt-sequence ] 'end'
    private SyntaxNode parseIfStmt() throws ParseException {
        match(TokenType.IF);
        SyntaxNode ifNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "if");
        ifNode.addChild(parseExp());          // Child 0: condition expression
        match(TokenType.THEN);
        ifNode.addChild(parseStmtSequence()); // Child 1: 'then' statement sequence

        if (check(TokenType.ELSE)) {
            advance();                        // consume 'else'
            ifNode.addChild(parseStmtSequence()); // Child 2: 'else' statement sequence
        }

        match(TokenType.END);
        return ifNode;
    }

    // repeat-stmt -> 'repeat' stmt-sequence 'until' exp
    private SyntaxNode parseRepeatStmt() throws ParseException {
        match(TokenType.REPEAT);
        SyntaxNode repeatNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "repeat");
        repeatNode.addChild(parseStmtSequence());
        match(TokenType.UNTIL);
        repeatNode.addChild(parseExp());
        return repeatNode;
    }

    // assign-stmt -> IDENTIFIER ':=' exp
    private SyntaxNode parseAssignStmt() throws ParseException {
        Token idTok = match(TokenType.IDENTIFIER);
        match(TokenType.ASSIGN);
        SyntaxNode assignNode = new SyntaxNode(
                SyntaxNode.Kind.STATEMENT,
                "assign (" + idTok.getValue() + ")"
        );
        assignNode.addChild(parseExp());
        return assignNode;
    }

    // read-stmt -> 'read' IDENTIFIER
    private SyntaxNode parseReadStmt() throws ParseException {
        match(TokenType.READ);
        Token idTok = match(TokenType.IDENTIFIER);
        return new SyntaxNode(SyntaxNode.Kind.STATEMENT, "read (" + idTok.getValue() + ")");
    }

    // write-stmt -> 'write' exp
    private SyntaxNode parseWriteStmt() throws ParseException {
        match(TokenType.WRITE);
        SyntaxNode writeNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");
        writeNode.addChild(parseExp());
        return writeNode;
    }

    // exp -> simple-exp [ ('<' | '=') simple-exp ]
    public SyntaxNode parseExp() throws ParseException {
        // TODO 1: SyntaxNode left = parseSimpleExp();
        // TODO 2: If check(TokenType.LESSTHAN) || check(TokenType.EQUAL):
        //           Token opTok = advance();
        //           SyntaxNode opNode = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "op (" + opTok.getValue() + ")");[cite: 5]
        //           opNode.addChild(left);
        //           opNode.addChild(parseSimpleExp());
        //           return opNode;
        // TODO 3: Return left;
        throw new UnsupportedOperationException("TODO: Implement parseExp");
    }

    // simple-exp -> term { ('+' | '-') term }
    private SyntaxNode parseSimpleExp() throws ParseException {
        // TODO 1: SyntaxNode left = parseTerm();
        // TODO 2: While check(TokenType.PLUS) || check(TokenType.MINUS):
        //           Token opTok = advance();
        //           SyntaxNode opNode = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "op (" + opTok.getValue() + ")");[cite: 5]
        //           opNode.addChild(left);
        //           opNode.addChild(parseTerm());
        //           left = opNode; // Left-associative chaining
        // TODO 3: Return left;
        throw new UnsupportedOperationException("TODO: Implement parseSimpleExp");
    }

    // term -> factor { ('*' | '/') factor }
    private SyntaxNode parseTerm() throws ParseException {
        // TODO: Mirror parseSimpleExp() using TokenType.MULT and TokenType.DIV
        throw new UnsupportedOperationException("TODO: Implement parseTerm");
    }

    // factor -> '(' exp ')' | NUMBER | IDENTIFIER
    private SyntaxNode parseFactor() throws ParseException {
        // TODO:
        //   If check(TokenType.OPENBRACKET):
        //     advance();
        //     SyntaxNode inner = parseExp();
        //     match(TokenType.CLOSEDBRACKET);
        //     return inner;
        //   If check(TokenType.NUMBER):
        //     Token numTok = advance();
        //     return new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (" + numTok.getValue() + ")");
        //   If check(TokenType.IDENTIFIER):
        //     Token idTok = advance();
        //     return new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (" + idTok.getValue() + ")");
        //   Otherwise:
        //     throw new ParseException(peek().getLine(), "Expected factor ('(', NUMBER, or IDENTIFIER), found '" + peek().getValue() + "'");[cite: 6]
        throw new UnsupportedOperationException("TODO: Implement parseFactor");
    }

    // --- Token Stream Navigation Helpers ---

    protected Token peek() {
        return tokens.get(Math.min(pos, tokens.size() - 1));
    }

    protected boolean check(TokenType type) {
        return peek().getType() == type;
    }

    protected Token advance() {
        Token current = peek();
        if (pos < tokens.size() - 1) pos++;
        return current;
    }

    private Token match(TokenType expected) throws ParseException {
        Token current = peek();
        if (current.getType() == expected) {
            return advance();
        }
        throw new ParseException(
                current.getLine(),
                "Expected " + expected + ", but found " + current.getType() + " ('" + current.getValue() + "')"
        );
    }
}
