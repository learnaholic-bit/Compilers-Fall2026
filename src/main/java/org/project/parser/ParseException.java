package org.project.parser;

public class ParseException extends Exception {
    private final int line;

    public ParseException(int line, String message) {
        super(line > 0 ? "Line " + line + ": " + message : message);
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}