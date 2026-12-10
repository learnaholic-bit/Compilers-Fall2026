# TINY Language Scanner & Parser

A Java 23 desktop compiler front-end for the TINY programming language. It includes both course deliverables in one application:

1. **Part 1 (Scanner):** Reads raw TINY source code using a DFA state machine, strips whitespace and `{ ... }` comments, and outputs `value, TYPE` tokens.
2. **Part 2 (Parser & GUI):** Parses either `(tokenvalue, tokentype)` lists or raw TINY source code using EBNF recursive descent, checks for syntax errors, and draws the syntax tree on a pan-and-zoom Swing canvas.

---

## How It Works

### Data Flow

Both input modes produce the same `List<Token>` ending with `ENDFILE` before `TinyParser` runs:

```mermaid
flowchart TD
    M1["Token List (value, TYPE)"] --> TLR["TokenListReader.parseLines()"]
    M2["Raw TINY Source"] --> SB["ScannerBridge.scanSource()"]
    SB --> TS["TinyScanner.getToken()"]
    TS --> SB

    TLR -->|"List of Token + ENDFILE"| TP["TinyParser.parse()"]
    SB -->|"List of Token + ENDFILE"| TP

    TLR -.->|"Format or value mismatch"| PE["ParseException (Line N)"]
    SB -.->|"Lexical error"| PE
    TP -.->|"Syntax error"| PE
    PE --> ERR["Red Status Bar and Error Dialog"]

    TP -->|"SyntaxNode root"| TXT["Console Indented Tree"]
    TP -->|"SyntaxNode root"| TLE["TreeLayoutEngine.layout()"]
    TLE --> TCP["TreeCanvasPanel (GUI and PNG Export)"]
```

### Key Components

- **Scanner (`TinyScanner`):** Scans characters across 6 DFA states (`START`, `IN_COMMENT`, `IN_NUMBER`, `IN_ID`, `IN_ASSIGN`, `DONE`), tracks line/column numbers, and uses `TokenType.lookup()` to classify keywords vs. identifiers.
- **Input Validation (`TokenListReader` & `ScannerBridge`):** `TokenListReader` requires exact uppercase token types (rejecting `ENDFILE` and `ERROR`), verifies each token value matches its type (e.g., digits for `NUMBER`, non-keyword letters for `IDENTIFIER`, `:=` for `ASSIGN`), and appends `ENDFILE`. `ScannerBridge` runs `TinyScanner` and converts any `ERROR` token into a `ParseException`.
- **Recursive-Descent Parser (`TinyParser`):** Implements the TINY EBNF rules with one-token lookahead (`peek`, `check`, `advance`, `match`), using loops for repeated statements and left-associative operators (`+`, `-`, `*`, `/`). It also verifies `ENDFILE` at the end so extra trailing tokens are rejected.
- **Syntax Tree & Layout (`SyntaxNode`, `TreeLayoutEngine`, `TreeCanvasPanel`):** Statements (`if`, `repeat`, `assign`, `read`, `write`) are drawn as blue rectangles, and expressions (`op`, `const`, `id`) are drawn as yellow ovals. Sub-expressions and branch bodies link downward (`children`), while `;`-separated statements link to the right (`sibling`). `TreeLayoutEngine` computes coordinates in two passes so sibling chains inside `then` branches never overlap `else` branches.

### Error Handling

- **File & Export Checks (`MainWindow`):** Rejects cancelled file dialogs, missing or unreadable files, directories, empty files, empty editor input, and exporting before a valid parse.
- **Lexical & Input Checks:** Reports line-accurate errors for invalid characters (`$`), lone `:`, unclosed `{` comments, missing commas, lowercase/unknown token types, or mismatched token value/type pairs.
- **Syntax Checks:** Reports the line and unexpected/expected token when keywords, parentheses, operands, or `end` markers are missing or extra tokens trail the program.

---

## Supported TINY Language

| Category | Elements / Patterns | Token Type |
| :--- | :--- | :--- |
| **Reserved Words** | `if`, `then`, `else`, `end`, `repeat`, `until`, `read`, `write` | `IF`, `THEN`, `ELSE`, `END`, `REPEAT`, `UNTIL`, `READ`, `WRITE` |
| **Special Symbols** | `+`, `-`, `*`, `/`, `=`, `<`, `(`, `)`, `;` | `PLUS`, `MINUS`, `MULT`, `DIV`, `EQUAL`, `LESSTHAN`, `OPENBRACKET`, `CLOSEDBRACKET`, `SEMICOLON` |
| **Assignment** | `:=` | `ASSIGN` |
| **Identifiers** | Sequences of letters (e.g., `fact`, `x`, `sum`) | `IDENTIFIER` |
| **Numbers** | Sequences of digits (e.g., `0`, `42`, `289`) | `NUMBER` |
| **Comments & Spaces** | `{ ... }`, spaces, tabs, newlines | Ignored by scanner |

### EBNF Grammar

```ebnf
program       -> stmt-sequence
stmt-sequence -> statement { ';' statement }
statement     -> if-stmt | repeat-stmt | assign-stmt | read-stmt | write-stmt
if-stmt       -> 'if' exp 'then' stmt-sequence [ 'else' stmt-sequence ] 'end'
repeat-stmt   -> 'repeat' stmt-sequence 'until' exp
assign-stmt   -> IDENTIFIER ':=' exp
read-stmt     -> 'read' IDENTIFIER
write-stmt    -> 'write' exp
exp           -> simple-exp [ ('<' | '=') simple-exp ]
simple-exp    -> term { ('+' | '-') term }
term          -> factor { ('*' | '/') factor }
factor        -> '(' exp ')' | NUMBER | IDENTIFIER
```

---

## How to Run

### 1. Parser GUI (Default Mode)

- **Windows Executable (no Java needed):** Double-click `TinyParser\TinyParser.exe` or run:
  ```cmd
  TinyParser\TinyParser.exe
  ```
- **Runnable JAR (requires Java 23+):**
  ```cmd
  java -jar tiny-parser.jar
  ```

In the GUI window, choose **Token List (value, TYPE)** or **Raw TINY Source** in the toolbar, paste text or click **Load File...**, and click **Parse & Draw Tree**. You can zoom with the mouse wheel, drag to pan, click **Fit Tree**, or save an image with **Export PNG...**.

### 2. Scanner CLI (Part 1 Mode)

Passing command-line arguments runs the lexical analyzer in terminal mode and writes `output.txt` (or your chosen output path):

- **Windows Console Executable:**
  ```cmd
  TinyParser\TinyParserCLI.exe test_files\test1.txt output.txt
  ```
- **Runnable JAR:**
  ```cmd
  java -jar tiny-parser.jar test_files\test1.txt output.txt
  ```

---

## Building and Testing

### Build the JAR and Windows Executables
Requires **JDK 23** (`javac`, `jar`, and `jpackage` on `PATH`). Run:

```cmd
build.bat
```

This cleans previous outputs, compiles all packages into `bin\`, creates `tiny-parser.jar`, and packages the standalone `TinyParser\` folder containing `TinyParser.exe` (GUI) and `TinyParserCLI.exe` (console).

### Run Unit Tests
Requires **Maven** and **JDK 23**:

```cmd
mvn test
```

Runs all 38 JUnit 5 tests across scanner ingestion, expression precedence, statement parsing, tree layout, and Swing UI behavior.

---

## Project Structure

```text
Scanner/
├── build.bat                              # Compiles sources and builds JAR + TinyParser EXE
├── pom.xml                                # Maven configuration (Java 23, JUnit 5.11.3)
├── README.md                              # Project overview and usage guide
├── tiny-parser.jar                        # Runnable JAR (GUI and CLI)
│
├── TinyParser/                            # Standalone Windows package (bundled runtime)
│   ├── TinyParser.exe                     # GUI desktop launcher
│   ├── TinyParserCLI.exe                  # Console launcher for Part 1 CLI mode
│   ├── app/                               # Packaged JAR and launcher configs
│   └── runtime/                           # Bundled Java runtime
│
├── src/
│   ├── main/java/org/project/
│   │   ├── Main.java                      # Entry point (GUI if no args, CLI scanner if args given)
│   │   ├── TinyScanner.java               # Part 1 DFA scanner
│   │   ├── Token.java                     # Token model (value, type, line, col)
│   │   ├── TokenType.java                 # TINY token enum, keyword lookup, strict validator
│   │   ├── parser/
│   │   │   ├── TokenListReader.java       # Parses and validates "value, TYPE" lines
│   │   │   ├── ScannerBridge.java         # Feeds raw TINY source through TinyScanner
│   │   │   ├── TinyParser.java            # Recursive-descent EBNF parser
│   │   │   ├── SyntaxNode.java            # AST node (children, sibling, layout coords)
│   │   │   └── ParseException.java        # Error exception with line numbers
│   │   └── ui/
│   │       ├── MainWindow.java            # Swing GUI window, file actions, and status bar
│   │       ├── TreeLayoutEngine.java      # Two-pass syntax tree coordinate layout
│   │       └── TreeCanvasPanel.java       # 2D syntax tree drawing, zoom/pan, PNG export
│   └── test/java/org/project/
│       ├── InputIngestionTest.java        # TokenListReader and ScannerBridge tests
│       ├── ParserExpressionTest.java      # Precedence, associativity, and Factorial tests
│       ├── ParserStatementTest.java       # Statement and control-flow tests
│       ├── TreeLayoutTest.java            # Layout spacing and PNG export tests
│       └── MainWindowTest.java            # Swing GUI and error-handling tests
│
└── test_files/
    ├── test1.txt .. test5.txt             # Part 1 raw TINY scanner inputs
    ├── output1.txt .. output5.txt         # Part 1 expected scanner outputs
    └── parser_tc01_*.txt .. parser_tc10_*.txt  # Part 2 parser inputs
```

---

## Test Files (`test_files/`)

### Part 1 Scanner Inputs
| Input | Output | Purpose |
| :--- | :--- | :--- |
| `test1.txt` | `output1.txt` | Factorial program with `if-then-else` and `repeat-until` |
| `test2.txt` | `output2.txt` | All reserved words, symbols, and a multi-line comment |
| `test3.txt` | `output3.txt` | Lexical error: invalid character `$` |
| `test4.txt` | `output4.txt` | Lexical error: standalone `:` instead of `:=` |
| `test5.txt` | `output5.txt` | Lexical error: unclosed `{` comment at EOF |

### Part 2 Parser Inputs
| File | Mode | Expected Result |
| :--- | :--- | :--- |
| `parser_tc01_factorial_tokens.txt` | Token List | `ACCEPTED` — standard factorial program |
| `parser_tc02_factorial_else_raw.txt` | Raw TINY | `ACCEPTED` — factorial with `else` branch and comment |
| `parser_tc03_precedence_raw.txt` | Raw TINY | `ACCEPTED` — parentheses, `*`/`/` precedence, `<` comparison |
| `parser_tc04_associativity_tokens.txt` | Token List | `ACCEPTED` — left-associative `-` and flexible comma spacing |
| `parser_tc05_nested_control_raw.txt` | Raw TINY | `ACCEPTED` — `if-then-else` nested inside `repeat-until` |
| `parser_tc06_lowercase_type_error.txt` | Token List | `NOT ACCEPTED` — lowercase token type on line 2 |
| `parser_tc07a_missing_comma_error.txt` | Token List | `NOT ACCEPTED` — missing comma on line 1 |
| `parser_tc07b_sentinel_error.txt` | Token List | `NOT ACCEPTED` — forbidden `ENDFILE` token on line 3 |
| `parser_tc08a_missing_end_error.txt` | Token List | `NOT ACCEPTED` — missing `end` before `ENDFILE` |
| `parser_tc08b_trailing_token_error.txt` | Token List | `NOT ACCEPTED` — stray `end` after statement sequence |
| `parser_tc09_lexical_error_raw.txt` | Raw TINY | `NOT ACCEPTED` — invalid character `$` via `ScannerBridge` |
| `parser_tc10_empty_file_error.txt` | Any | Error on load (`Selected file is empty`) |
