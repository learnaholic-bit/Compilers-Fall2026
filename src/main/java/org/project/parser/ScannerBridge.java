package org.project.parser;

import org.project.TinyScanner;
import org.project.Token;
import org.project.TokenType;

import java.util.ArrayList;
import java.util.List;

public class ScannerBridge {
    /**
     * Feeds raw TINY source code through Part 1's TinyScanner and returns
     * a validated List<Token> terminated by ENDFILE.
     */
    public static List<Token> scanSource(String sourceCode) throws ParseException {
        if (sourceCode == null || sourceCode.isBlank()) {
            throw new ParseException(0, "Input TINY source code is empty.");
        }

        TinyScanner scanner = new TinyScanner(sourceCode);
        List<Token> tokens = new ArrayList<>();

        while (true) {
            Token tok = scanner.getToken();
            if (tok.getType() == TokenType.ERROR) {
                throw new ParseException(tok.getLine(), "Lexical Error: " + tok.getValue());
            }
            tokens.add(tok);
            if (tok.getType() == TokenType.ENDFILE) {
                break;
            }
        }
        return tokens;
    }
}