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
     * read, READ
     * x, IDENTIFIER
     */
    public static List<Token> parseLines(String rawText) throws ParseException {
        if (rawText == null || rawText.isBlank()) {
            throw new ParseException(0, "Input is empty.");
        }

        List<Token> tokens = new ArrayList<>();
        String[] lines = rawText.split("\\R");

        for (int i = 0; i < lines.length; i++) {
            int lineNum = i + 1;
            String line = lines[i].trim();
            if (line.isEmpty())
                continue;

            int commaIdx = line.lastIndexOf(',');
            if (commaIdx < 0) {
                throw new ParseException(lineNum, "Invalid format '" + line + "'. Expected 'tokenvalue, tokentype'.");
            }

            String tokenValue = line.substring(0, commaIdx).trim();
            String tokenTypeStr = line.substring(commaIdx + 1).trim();

            if (tokenValue.isEmpty() || tokenTypeStr.isEmpty()) {
                throw new ParseException(lineNum,
                        "Invalid format '" + line + "'. Both token value and token type are required.");
            }

            TokenType type;
            try {
                type = TokenType.fromStrictName(tokenTypeStr);
            } catch (IllegalArgumentException ex) {
                throw new ParseException(lineNum, ex.getMessage());
            }

            validateTokenValue(tokenValue, type, lineNum);
            tokens.add(new Token(tokenValue, type, lineNum, 0));
        }

        if (tokens.isEmpty()) {
            throw new ParseException(0, "No valid tokens found.");
        }

        tokens.add(new Token("", TokenType.ENDFILE, lines.length + 1, 0));
        return tokens;
    }

    private static void validateTokenValue(String value, TokenType type, int lineNum) throws ParseException {
        boolean valid = switch (type) {
            case NUMBER -> value.chars().allMatch(Character::isDigit);
            case IDENTIFIER -> value.chars().allMatch(Character::isLetter)
                    && TokenType.lookup(value) == TokenType.IDENTIFIER;
            case ASSIGN -> ":=".equals(value);
            default -> TokenType.lookup(value) == type;
        };

        if (!valid) {
            throw new ParseException(lineNum,
                    "Token value '" + value + "' does not match token type " + type.name() + ".");
        }
    }
}