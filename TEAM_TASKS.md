# TINY Parser Project — Independent 5-Member Task Division

> **Scope Note:** Final `build.bat` packaging (`TinyParser.exe`), end-to-end integration validation, and the final LMS report are handled separately by the project lead. Each member below owns an independent slice and can verify their part alone with **JUnit unit tests**.

---

## Starter Prerequisites (Already Applied)

The two shared contract blockers are already in place in the repo so all 5 members can branch and test immediately:
1. [`SyntaxNode.addChild(...)`](file:///d:/Eng/Senior2/Fall2026/Compilers/Project/Scanner/src/main/java/org/project/parser/SyntaxNode.java#L27-L31) and [`SyntaxNode.setSibling(...)`](file:///d:/Eng/Senior2/Fall2026/Compilers/Project/Scanner/src/main/java/org/project/parser/SyntaxNode.java#L33-L35) are implemented so Members 2, 3, and 4 can build and assert ASTs independently.
2. [`TinyParser.parseExp()`](file:///d:/Eng/Senior2/Fall2026/Compilers/Project/Scanner/src/main/java/org/project/parser/TinyParser.java#L115) is `public` (`public SyntaxNode parseExp()`), allowing Member 2 to override/stub it in `ParserStatementTest` and Member 3 to call it directly in `ParserExpressionTest` across `org.project` test packages.

---

## Overview & Quick Reference

| Member | Role | Owned Files | Unit Test Command | Deliverable (Definition of Done) |
| :--- | :--- | :--- | :--- | :--- |
| **Member 1** | AST String & Input Ingestion | `SyntaxNode.java` (`buildIndentedString`), `TokenListReader.java`, `InputIngestionTest.java` | `mvn test -Dtest=InputIngestionTest` | Indented tree string + strict `tokenvalue, tokentype` reader + all ingestion tests passing |
| **Member 2** | Parser — Program & Statements | `TinyParser.java` *(Top Half)*, `ParserStatementTest.java` | `mvn test -Dtest=ParserStatementTest` | Statement & control-flow rules + statement/error tests passing alone (via `parseExp()` stub) |
| **Member 3** | Parser — Expressions & Precedence | `TinyParser.java` *(Bottom Half)*, `ParserExpressionTest.java` | `mvn test -Dtest=ParserExpressionTest` | Left-associative expression rules + precedence/error tests passing alone (calling `parseExp()`) |
| **Member 4** | Tree Layout & Java2D Canvas | `TreeLayoutEngine.java`, `TreeCanvasPanel.java`, `TreeLayoutTest.java` | `mvn test -Dtest=TreeLayoutTest` | Overlap-free layout, pan/zoom, `fitToView()`, PNG export + layout/canvas unit tests passing |
| **Member 5** | Desktop GUI & Error Handling | `MainWindow.java` (+ `MainWindowTest.java`) | `mvn test -Dtest=MainWindowTest` | Complete Swing GUI, mode switcher, sample loader, toolbar actions, and defensive error handling |

---

## Member 1 — AST Formatting & Input Ingestion

### Files Owned
- `src/main/java/org/project/parser/SyntaxNode.java` (`buildIndentedString`)
- `src/main/java/org/project/parser/TokenListReader.java`
- `src/test/java/org/project/InputIngestionTest.java`

### Tasks
- **`SyntaxNode.java`**
  - [ ] Implement `buildIndentedString(StringBuilder sb, int indent)`:
    - Append `" ".repeat(indent) + "[" + kind + "] " + label + "\n"`
    - Recurse on each child with `indent + 2`
    - Recurse on `sibling` (if non-null) with the same `indent`
- **`TokenListReader.java`**
  - [ ] Implement `parseLines(String rawText)`:
    - Throw `ParseException(0, ...)` if `rawText == null || rawText.isBlank()`.
    - Split lines, skip blank lines, and split each line on comma cleanly (`lastIndexOf(',')` or strict 2-part split) so formats like `x ,IDENTIFIER` and `4,NUMBER` work.
    - Reject missing comma, empty `tokenValue`, or empty `tokenTypeStr` with `ParseException(lineNum, ...)`.
    - Convert `tokenTypeStr` using `TokenType.fromStrictName(tokenTypeStr)` and wrap `IllegalArgumentException` in `ParseException(lineNum, ...)`.
    - Reject if no valid tokens were found, then append `new Token("", TokenType.ENDFILE, lines.length + 1, 0)`.
  - [ ] Remove unused imports (`IOException`, `Files`, `Path`).
- **`InputIngestionTest.java`**
  - [ ] Complete `parsesValidTokenListAndAppendsEndfile()`
  - [ ] Complete `rejectsLowercaseOrUnknownTokenTypes()`
  - [ ] Complete `rejectsEmptyInputAndMissingComma()`
  - [ ] Complete `scansRawTinyCodeViaScannerBridge()`
  - [ ] Add unit tests for `SyntaxNode.toIndentedString()`, varied comma spacing (`x ,IDENTIFIER`), and rejecting manual `ENDFILE` / `ERROR` lines.

### How to Test Alone
```bash
mvn test -Dtest=InputIngestionTest
```

### Deliverable
- Working `SyntaxNode.buildIndentedString(...)` and `TokenListReader.parseLines(...)` with all `InputIngestionTest` unit tests passing.

---

## Member 2 — Recursive-Descent Parser (Program & Statements)

### Files Owned
- `src/main/java/org/project/parser/TinyParser.java` *(Top Half: lines 12–112)*
- `src/test/java/org/project/ParserStatementTest.java`

### Tasks
- **`TinyParser.java` (Top Half)**
  - [ ] Guard against `tokens == null || tokens.isEmpty()` in `TinyParser(...)` or `parse()` so `peek()` cannot throw `IndexOutOfBoundsException`.
  - [ ] Implement `parseProgram()`: parse `parseStmtSequence()`, call `match(TokenType.ENDFILE)` to reject trailing tokens, and return root.
  - [ ] Implement `parseStmtSequence()`: parse first statement (`head`), loop while `check(TokenType.SEMICOLON)`, consume `;`, parse next statement, and chain horizontally via `tail.setSibling(next)`.
  - [ ] Implement `parseStatement()`: switch on `peek().getType()` for `IF`, `REPEAT`, `IDENTIFIER`, `READ`, `WRITE`; throw `ParseException(peek().getLine(), ...)` on anything else.
  - [ ] Remove the stale `// TODO: Support optional 'else' branch` comment in `parseIfStmt()` (`else` is already implemented).
  - [ ] Implement `parseRepeatStmt()`: `repeat` `stmt-sequence` `until` `exp` -> `SyntaxNode(Kind.STATEMENT, "repeat")` with children `[bodyHead, condExp]`.
  - [ ] Implement `parseAssignStmt()`: `IDENTIFIER` `:=` `exp` -> `SyntaxNode(Kind.STATEMENT, "assign (" + id + ")")` with child `[exp]`.
  - [ ] Implement `parseReadStmt()`: `read` `IDENTIFIER` -> `SyntaxNode(Kind.STATEMENT, "read (" + id + ")")`.
  - [ ] Implement `parseWriteStmt()`: `write` `exp` -> `SyntaxNode(Kind.STATEMENT, "write")` with child `[exp]`.
- **`ParserStatementTest.java`**
  - [ ] Add a local helper subclass inside `ParserStatementTest` extending `TinyParser` that overrides `public SyntaxNode parseExp()` (consuming tokens up to `THEN`, `UNTIL`, `SEMICOLON`, `ELSE`, `END`, or `ENDFILE` and returning a dummy `SyntaxNode(Kind.EXPRESSION, "stub-exp")`) so all statement tests run **without Member 3**.
  - [ ] Complete `chainsSequentialStatementsViaSiblings()`, `parsesIfStatementWithOptionalElseBranch()`, and `rejectsMissingEndOrTrailingTokens()`.
  - [ ] Add unit tests for `repeat-until` and `assign` statements.

### How to Test Alone
```bash
mvn test -Dtest=ParserStatementTest
```

### Deliverable
- Complete statement-level recursive-descent rules in the top half of `TinyParser.java` with all `ParserStatementTest` unit tests passing alone.

---

## Member 3 — Recursive-Descent Parser (Expressions & Precedence)

### Files Owned
- `src/main/java/org/project/parser/TinyParser.java` *(Bottom Half: lines 114–163)*
- `src/test/java/org/project/ParserExpressionTest.java`

### Tasks
- **`TinyParser.java` (Bottom Half)**
  - [ ] Implement `parseExp()` (keep it `public`): `simple-exp [ ('<' | '=') simple-exp ]` -> returns `left`, or `SyntaxNode(Kind.EXPRESSION, "op (<)" | "op (=)")` with children `[left, right]`.
  - [ ] Implement `parseSimpleExp()`: `term { ('+' | '-') term }` using a `while` loop for left-associativity (`op (+)` / `op (-)`).
  - [ ] Implement `parseTerm()`: `factor { ('*' | '/') factor }` using a `while` loop for left-associativity (`op (*)` / `op (/)`).
  - [ ] Implement `parseFactor()`:
    - `'(' exp ')'`: consume `(`, parse `exp`, match `)`, and return the inner `exp` node directly (no parentheses node in the AST).
    - `NUMBER`: return `SyntaxNode(Kind.EXPRESSION, "const (" + val + ")")`.
    - `IDENTIFIER`: return `SyntaxNode(Kind.EXPRESSION, "id (" + val + ")")`.
    - Otherwise throw `ParseException(peek().getLine(), ...)`.
  - [ ] Remove leftover `[cite: 5]` / `[cite: 6]` strings from comments in `TinyParser.java`.
- **`ParserExpressionTest.java`**
  - [ ] Test expression rules directly via `new TinyParser(exprTokens).parseExp()` (independent of Member 2's statement methods):
    - Precedence & parentheses: `(1 + 2) * 3` -> `"op (*)"` with left `"op (+)"` and right `"const (3)"`.
    - Left-associativity: `10 - 3 - 2` -> outer `"op (-)"` with left `"op (-)"` and right `"const (2)"`.
    - Comparison operators: `x + 1 < y * 2`.
    - Syntax errors: unclosed `(`, missing operand after `+` (assert `ParseException`).
  - [ ] Keep `parsesCompleteAssignmentFactorialProgram()` (using `parse()`) ready for post-merge verification, and remove `[cite: 5]` comments.

### How to Test Alone
```bash
mvn test -Dtest=ParserExpressionTest
```

### Deliverable
- Complete expression-level recursive-descent rules in the bottom half of `TinyParser.java` with all standalone expression, precedence, associativity, and error unit tests passing.

---

## Member 4 — Tree Layout Engine & Java2D Canvas

### Files Owned
- `src/main/java/org/project/ui/TreeLayoutEngine.java`
- `src/main/java/org/project/ui/TreeCanvasPanel.java`
- `src/test/java/org/project/TreeLayoutTest.java`

### Tasks
- **`TreeLayoutEngine.java`**
  - [ ] Implement `computeSubtreeWidth(SyntaxNode node)`:
    - Guard `!node.getChildren().isEmpty()` before adding `H_GAP * (children.size() - 1)` so leaf nodes don't subtract `H_GAP`.
    - Compute `ownBlockWidth = Math.max(NODE_WIDTH, childrenWidth)` and store via `node.setSubtreeWidth(ownBlockWidth)`.
    - If `node.getSibling() != null`, return `ownBlockWidth + SIBLING_GAP + computeSubtreeWidth(node.getSibling())`; else return `ownBlockWidth`.
  - [ ] Implement `assignCoordinates(SyntaxNode node, double startX, double y)`:
    - Set `node.setX(startX + node.getSubtreeWidth() / 2.0)` and `node.setY(y)`.
    - **Critical:** When laying out `node.getChildren()`, compute the children span and advance `childX` using each child's **full chain width (own block + its siblings)**, *not* `child.getSubtreeWidth()` alone—otherwise sibling chains inside an `if` `then`-branch will overlap an `else`-branch.
    - Place `node.getSibling()` at `startX + node.getSubtreeWidth() + SIBLING_GAP` on the same `y`.
- **`TreeCanvasPanel.java`**
  - [ ] Implement `initMouseControls()`: click-and-drag panning (`offsetX`, `offsetY`) and mouse-wheel zoom (`zoom`, clamped to sensible min/max bounds).
  - [ ] Implement `drawEdges(Graphics2D g2, SyntaxNode node)`: draw parent-to-child lines and horizontal sibling lines recursively.
  - [ ] Implement `drawNodes(Graphics2D g2, SyntaxNode node)`: draw rectangles for `Kind.STATEMENT`, ovals for `Kind.EXPRESSION`, and center `node.getLabel()` with `FontMetrics`.
  - [ ] Implement **`fitToView()`**: compute the full tree bounding box from node `(x, y)` coordinates + `NODE_WIDTH`/`NODE_HEIGHT` and set `zoom`, `offsetX`, `offsetY` to fit and center the tree inside the panel, then `repaint()`.
  - [ ] Implement `exportToPng(File file)`: render the full tree bounding box (with white background and non-zero dimension guard) into a `BufferedImage`, call `g2.dispose()`, and write via `ImageIO.write(image, "png", file)`. Remove `[cite: 6]` comment.
- **`TreeLayoutTest.java`**
  - [ ] Complete `placesChildrenBelowParentAndSiblingsToTheRight()`.
  - [ ] Add a layout test for an `if` node whose `then` child has a sibling chain and also has an `else` child, asserting zero horizontal overlap.
  - [ ] Add unit tests for `TreeCanvasPanel`: construct a `SyntaxNode` tree, call `panel.setSize(800, 600)`, `panel.setRoot(root)`, `panel.fitToView()`, `panel.resetView()`, paint into a `BufferedImage`, and call `panel.exportToPng(tempFile)` asserting a valid, non-empty PNG file is created.

### How to Test Alone
```bash
mvn test -Dtest=TreeLayoutTest
```

### Deliverable
- Overlap-free `TreeLayoutEngine`, complete `TreeCanvasPanel` (`fitToView()`, `exportToPng()`, rendering, mouse controls), and all `TreeLayoutTest` unit tests passing.

---

## Member 5 — Desktop GUI & Defensive Error Handling

### Files Owned
- `src/main/java/org/project/ui/MainWindow.java`
- `src/test/java/org/project/MainWindowTest.java` *(new unit test file for UI & error-handling checks)*

### Tasks
- **`MainWindow.java`**
  - [ ] Implement `initLayout()`:
    - Build top `JToolBar` with:
      - `"Load File..."` -> `onLoadFile()`
      - `"Load Factorial Sample"` -> populates `inputArea` with the sample matching the active input mode
      - Input mode `JComboBox<String>` (`"Token List (value, TYPE)"` and `"Raw TINY Source"`)
      - `"Parse & Draw Tree"` -> `onParse()`
      - `"Fit Tree"` -> `canvasPanel.fitToView()`
      - `"Reset Zoom"` -> `canvasPanel.resetView()`
      - `"Export PNG..."` -> `onExportPng()`
    - Add `JSplitPane(HORIZONTAL_SPLIT, new JScrollPane(inputArea), canvasPanel)` with divider location `320`.
    - Add status panel at `BorderLayout.SOUTH` containing `statusLabel`.
  - [ ] Include the Factorial sample string constants directly in `MainWindow` (token-list format and raw TINY format; do **not** reference `ParserExpressionTest` in `src/test`).
  - [ ] Make helper methods/state testable (e.g., package-private/public accessors or helper methods like `loadFile(File)` and `exportPng(File)` separated from `JFileChooser` dialogs) so unit tests can verify file-missing, empty-file, mode-switching, and export error handling without blocking on modal dialogs.
  - [ ] Implement `onLoadFile()` with defensive checks:
    - Cancel or `null` file (`result != JFileChooser.APPROVE_OPTION || chooser.getSelectedFile() == null`) -> `showError(...)` without crashing.
    - Non-existent, directory, unreadable, or empty file -> `showError(...)`.
    - Catch `IOException` -> `showError(...)`.
  - [ ] Update `onParse()`:
    - Switch between `TokenListReader.parseLines(text)` and `ScannerBridge.scanSource(text)` depending on the input mode dropdown.
    - On success: `canvasPanel.setRoot(root)`, update `statusLabel` (`ACCEPTED: ...`), and keep console fallback output (`System.out.println(root.toIndentedString())`).
    - On `ParseException`: `canvasPanel.setRoot(null)` and call `showError("NOT ACCEPTED - " + ex.getMessage())`.
  - [ ] Implement `onExportPng()`:
    - Guard if no tree is currently drawn (`root == null` / track `hasTree`) and show an error/warning dialog instead of exporting a blank image.
    - Handle `JFileChooser.showSaveDialog(this)` cancellation gracefully.
    - Auto-append `.png` if missing (case-insensitive), call `canvasPanel.exportToPng(file)`, and catch `IOException` -> `showError(...)`.
- **`MainWindowTest.java`**
  - [ ] Add unit tests (using `SwingUtilities.invokeAndWait` and `@TempDir`) verifying:
    - Toolbar buttons, mode dropdown, split pane, and status label are created properly.
    - `"Load Factorial Sample"` populates `inputArea` for both input modes.
    - `loadFile(...)` rejects missing/unreadable/empty files cleanly and loads valid files (`test_files/test1.txt`).
    - Mode switcher routes to `ScannerBridge` in Raw TINY mode (catching lexical errors on invalid input without crashing).
    - `exportPng(...)` rejects exporting when no tree is loaded and auto-appends `.png` when given a path without extension.

### How to Test Alone
```bash
mvn test -Dtest=MainWindowTest
```
*(Optional quick visual sanity check: run `org.project.Main` with no args to inspect the window layout.)*

### Deliverable
- Complete, responsive `MainWindow.java` with both input modes, `Fit Tree`, `Export PNG`, sample loading, defensive error handling, and all `MainWindowTest` unit tests passing.
