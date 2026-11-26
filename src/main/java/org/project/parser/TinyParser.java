package org.project.parser;

import org.project.Token;
import org.project.TokenType;

import java.util.List;

public class TinyParser {
    private final List<Token> tokens;
    private int pos = 0;

    public TinyParser(List<Token> tokens) {
        this.tokens = tokens;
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
        // TODO 1: SyntaxNode root = parseStmtSequence();
        // TODO 2: match(TokenType.ENDFILE); // Reject extra unparsed tokens at end
        // TODO 3: return root;
        throw new UnsupportedOperationException("TODO: Implement parseProgram");
    }

    // stmt-sequence -> statement { ';' statement }
    private SyntaxNode parseStmtSequence() throws ParseException {
        // TODO 1: Parse first statement: SyntaxNode head = parseStatement();
        // TODO 2: Track tail = head;
        // TODO 3: While check(TokenType.SEMICOLON):
        //           advance(); // consume ';'
        //           SyntaxNode next = parseStatement();
        //           tail.setSibling(next);
        //           tail = next;
        // TODO 4: Return head;
        throw new UnsupportedOperationException("TODO: Implement parseStmtSequence");
    }

    // statement -> if-stmt | repeat-stmt | assign-stmt | read-stmt | write-stmt
    private SyntaxNode parseStatement() throws ParseException {
        // TODO: Switch on peek().getType():
        //   IF         -> return parseIfStmt();
        //   REPEAT     -> return parseRepeatStmt();
        //   IDENTIFIER -> return parseAssignStmt();
        //   READ       -> return parseReadStmt();
        //   WRITE      -> return parseWriteStmt();
        //   default    -> throw new ParseException(peek().getLine(), "Unexpected token '" + peek().getValue() + "'");
        throw new UnsupportedOperationException("TODO: Implement parseStatement");
    }

    // if-stmt -> 'if' exp 'then' stmt-sequence [ 'else' stmt-sequence ] 'end'
    private SyntaxNode parseIfStmt() throws ParseException {
        match(TokenType.IF);
        SyntaxNode ifNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "if");
        ifNode.addChild(parseExp());          // Child 0: condition expression
        match(TokenType.THEN);
        ifNode.addChild(parseStmtSequence()); // Child 1: 'then' statement sequence

        // TODO: Support optional 'else' branch
        if (check(TokenType.ELSE)) {
            advance();                        // consume 'else'
            ifNode.addChild(parseStmtSequence()); // Child 2: 'else' statement sequence
        }

        match(TokenType.END);
        return ifNode;
    }

    // repeat-stmt -> 'repeat' stmt-sequence 'until' exp
    private SyntaxNode parseRepeatStmt() throws ParseException {
        // TODO 1: match(TokenType.REPEAT);
        // TODO 2: Create node: new SyntaxNode(SyntaxNode.Kind.STATEMENT, "repeat")
        // TODO 3: node.addChild(parseStmtSequence());
        // TODO 4: match(TokenType.UNTIL);
        // TODO 5: node.addChild(parseExp());
        // TODO 6: Return node;
        throw new UnsupportedOperationException("TODO: Implement parseRepeatStmt");
    }

    // assign-stmt -> IDENTIFIER ':=' exp
    private SyntaxNode parseAssignStmt() throws ParseException {
        // TODO 1: Token idTok = match(TokenType.IDENTIFIER);
        // TODO 2: match(TokenType.ASSIGN);
        // TODO 3: Create node: new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (" + idTok.getValue() + ")")
        // TODO 4: node.addChild(parseExp());
        // TODO 5: Return node;
        throw new UnsupportedOperationException("TODO: Implement parseAssignStmt");
    }

    // read-stmt -> 'read' IDENTIFIER
    private SyntaxNode parseReadStmt() throws ParseException {
        // TODO 1: match(TokenType.READ);
        // TODO 2: Token idTok = match(TokenType.IDENTIFIER);
        // TODO 3: Return new SyntaxNode(SyntaxNode.Kind.STATEMENT, "read (" + idTok.getValue() + ")");
        throw new UnsupportedOperationException("TODO: Implement parseReadStmt");
    }

    // write-stmt -> 'write' exp
    private SyntaxNode parseWriteStmt() throws ParseException {
        // TODO 1: match(TokenType.WRITE);
        // TODO 2: Create node: new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write")
        // TODO 3: node.addChild(parseExp());
        // TODO 4: Return node;
        throw new UnsupportedOperationException("TODO: Implement parseWriteStmt");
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

    private Token peek() {
        return tokens.get(Math.min(pos, tokens.size() - 1));
    }

    private boolean check(TokenType type) {
        return peek().getType() == type;
    }

    private Token advance() {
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