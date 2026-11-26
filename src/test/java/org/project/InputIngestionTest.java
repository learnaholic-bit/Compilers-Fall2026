package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.ScannerBridge;
import org.project.parser.TokenListReader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InputIngestionTest {

    @Test
    void parsesValidTokenListAndAppendsEndfile() throws ParseException {
        String input = """
                read, READ
                x, IDENTIFIER
                ;, SEMICOLON
                """;
        // TODO 1: Call TokenListReader.parseLines(input)
        // TODO 2: Assert list size is 4 (3 tokens + ENDFILE)
        // TODO 3: Assert token 0 has value "read" and type TokenType.READ
        // TODO 4: Assert last token has type TokenType.ENDFILE
    }

    @Test
    void rejectsLowercaseOrUnknownTokenTypes() {
        String badInput = "x, identifier\n";
        // TODO: Assert assertThrows(ParseException.class, () -> TokenListReader.parseLines(badInput))
        //       and verify exception message mentions line 1
    }

    @Test
    void rejectsEmptyInputAndMissingComma() {
        // TODO 1: Assert TokenListReader.parseLines("   ") throws ParseException
        // TODO 2: Assert TokenListReader.parseLines("read READ") throws ParseException
    }

    @Test
    void scansRawTinyCodeViaScannerBridge() throws ParseException {
        String code = "read x; write x + 1";
        // TODO: Call ScannerBridge.scanSource(code) and assert token types:
        //       READ, IDENTIFIER, SEMICOLON, WRITE, IDENTIFIER, PLUS, NUMBER, ENDFILE
    }
}