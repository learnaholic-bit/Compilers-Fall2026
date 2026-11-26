package org.project.parser;

import org.project.Token;
import org.project.TokenType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TokenListReader {

    /**
     * Parses lines formatted as: tokenvalue, tokentype
     * Example:
     *   read, READ
     *   x, IDENTIFIER
     */
    public static List<Token> parseLines(String rawText) throws ParseException {
        // TODO 1: If rawText == null || rawText.isBlank(), throw ParseException(0, "Input is empty.")
        List<Token> tokens = new ArrayList<>();
        String[] lines = rawText.split("\\R");

        for (int i = 0; i < lines.length; i++) {
            int lineNum = i + 1;
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            // TODO 2: Split line using line.split(",", -1)
            //         Note: Ensure comma token itself (if ever used) or extra commas are handled cleanly:
            //         Using lastIndexOf(',') is safer if tokenvalue contains symbols!
            // TODO 3: Extract tokenValue (trimmed) and tokenTypeStr (trimmed)
            //         If missing comma, empty tokenValue, or empty tokenTypeStr -> throw ParseException(lineNum, ...)
            // TODO 4: Convert tokenTypeStr via TokenType.fromStrictName(tokenTypeStr)
            //         Catch IllegalArgumentException and throw ParseException(lineNum, "Invalid token type: " + tokenTypeStr)
            // TODO 5: Add new Token(tokenValue, type, lineNum, 0) to tokens
        }

        // TODO 6: If tokens.isEmpty(), throw ParseException(0, "No valid tokens found.")
        // TODO 7: Append sentinel: tokens.add(new Token("", TokenType.ENDFILE, lines.length + 1, 0))
        return tokens;
    }
}