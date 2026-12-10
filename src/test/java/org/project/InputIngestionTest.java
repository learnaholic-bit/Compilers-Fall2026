package org.project;

import org.junit.jupiter.api.Test;
import org.project.parser.ParseException;
import org.project.parser.ScannerBridge;
import org.project.parser.SyntaxNode;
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
                List<Token> tokens = TokenListReader.parseLines(input);

                assertEquals(4, tokens.size());
                assertEquals("read", tokens.get(0).getValue());
                assertEquals(TokenType.READ, tokens.get(0).getType());
                assertEquals("x", tokens.get(1).getValue());
                assertEquals(TokenType.IDENTIFIER, tokens.get(1).getType());
                assertEquals(";", tokens.get(2).getValue());
                assertEquals(TokenType.SEMICOLON, tokens.get(2).getType());
                assertEquals(TokenType.ENDFILE, tokens.get(3).getType());
        }

        @Test
        void handlesVariedCommaSpacingAndBlankLines() throws ParseException {
                String input = """

                                x ,IDENTIFIER
                                :=, ASSIGN
                                4,NUMBER

                                  fact  ,  IDENTIFIER
                                """;
                List<Token> tokens = TokenListReader.parseLines(input);

                assertEquals(5, tokens.size());
                assertEquals("x", tokens.get(0).getValue());
                assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
                assertEquals(2, tokens.get(0).getLine());
                assertEquals(":=", tokens.get(1).getValue());
                assertEquals(TokenType.ASSIGN, tokens.get(1).getType());
                assertEquals("4", tokens.get(2).getValue());
                assertEquals(TokenType.NUMBER, tokens.get(2).getType());
                assertEquals("fact", tokens.get(3).getValue());
                assertEquals(TokenType.IDENTIFIER, tokens.get(3).getType());
                assertEquals(TokenType.ENDFILE, tokens.get(4).getType());
        }

        @Test
        void rejectsLowercaseOrUnknownTokenTypes() {
                String badInput = "x, identifier\n";
                ParseException ex = assertThrows(ParseException.class, () -> TokenListReader.parseLines(badInput));
                assertEquals(1, ex.getLine());
                assertTrue(ex.getMessage().contains("Line 1"), "Expected line 1 in message: " + ex.getMessage());

                String unknownInput = "read, READ\nx, UNKNOWN_TYPE\n";
                ParseException unknownEx = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines(unknownInput));
                assertEquals(2, unknownEx.getLine());
                assertTrue(unknownEx.getMessage().contains("Line 2"));
        }

        @Test
        void rejectsManualSentinelTokens() {
                ParseException endfileEx = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("eof, ENDFILE\n"));
                assertEquals(1, endfileEx.getLine());

                ParseException errorEx = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("bad, ERROR\n"));
                assertEquals(1, errorEx.getLine());
        }

        @Test
        void rejectsEmptyInputAndMissingComma() {
                assertThrows(ParseException.class, () -> TokenListReader.parseLines(null));
                assertThrows(ParseException.class, () -> TokenListReader.parseLines("   \n\t  "));

                ParseException missingComma = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("read READ"));
                assertEquals(1, missingComma.getLine());

                ParseException emptyValue = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines(", READ"));
                assertEquals(1, emptyValue.getLine());

                ParseException emptyType = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("read,   "));
                assertEquals(1, emptyType.getLine());
        }

        @Test
        void rejectsMismatchedTokenValueAndType() {
                ParseException numWithAlpha = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("abc, NUMBER\n"));
                assertEquals(1, numWithAlpha.getLine());

                ParseException idWithDigits = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("123, IDENTIFIER\n"));
                assertEquals(1, idWithDigits.getLine());

                ParseException keywordAsId = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("if, IDENTIFIER\n"));
                assertEquals(1, keywordAsId.getLine());

                ParseException wrongSymbol = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("=, ASSIGN\n"));
                assertEquals(1, wrongSymbol.getLine());

                ParseException wrongKeyword = assertThrows(ParseException.class,
                                () -> TokenListReader.parseLines("read, READ\nwrite, READ\n"));
                assertEquals(2, wrongKeyword.getLine());
        }

        @Test
        void scansRawTinyCodeViaScannerBridge() throws ParseException {
                String code = "read x; write x + 1";
                List<Token> tokens = ScannerBridge.scanSource(code);

                assertEquals(
                                List.of(
                                                TokenType.READ,
                                                TokenType.IDENTIFIER,
                                                TokenType.SEMICOLON,
                                                TokenType.WRITE,
                                                TokenType.IDENTIFIER,
                                                TokenType.PLUS,
                                                TokenType.NUMBER,
                                                TokenType.ENDFILE),
                                tokens.stream().map(Token::getType).toList());
        }

        @Test
        void rejectsBlankOrLexicallyInvalidRawCodeViaScannerBridge() {
                assertThrows(ParseException.class, () -> ScannerBridge.scanSource("   "));
                assertThrows(ParseException.class, () -> ScannerBridge.scanSource("read x; $"));
        }

        @Test
        void formatsSyntaxTreeAsIndentedString() {
                SyntaxNode readNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "read (x)");

                SyntaxNode ifNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "if");
                SyntaxNode condNode = new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "op (<)");
                condNode.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (0)"));
                condNode.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (x)"));

                SyntaxNode assignNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "assign (fact)");
                assignNode.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "const (1)"));

                SyntaxNode writeNode = new SyntaxNode(SyntaxNode.Kind.STATEMENT, "write");
                writeNode.addChild(new SyntaxNode(SyntaxNode.Kind.EXPRESSION, "id (fact)"));

                assignNode.setSibling(writeNode);
                ifNode.addChild(condNode);
                ifNode.addChild(assignNode);
                readNode.setSibling(ifNode);

                String expected = """
                                [STATEMENT] read (x)
                                [STATEMENT] if
                                  [EXPRESSION] op (<)
                                    [EXPRESSION] const (0)
                                    [EXPRESSION] id (x)
                                  [STATEMENT] assign (fact)
                                    [EXPRESSION] const (1)
                                  [STATEMENT] write
                                    [EXPRESSION] id (fact)
                                """;

                assertEquals(expected, readNode.toIndentedString());
        }
}