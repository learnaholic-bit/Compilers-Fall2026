## 1. Architectural Checklist & Design Notes

Keep this checklist as your shared technical contract while building and reviewing the codebase:

* **Keep Part 1 Files in Place:** Leave `TinyScanner.java`, `Token.java`, and `TokenType.java` in `org.project`. Only add `getLine()` / `getCol()` to `Token` and `ELSE` + `fromStrictName(...)` to `TokenType` so existing Part 1 imports stay intact.
* **Enforce Exact Token Spelling & Casing:** `TokenType.fromStrictName(String)` must validate exact uppercase names matching the specification table (`SEMICOLON`, `IF`, `THEN`, `END`, `REPEAT`, `UNTIL`, `IDENTIFIER`, `ASSIGN`, `READ`, `WRITE`, `LESSTHAN`, `EQUAL`, `PLUS`, `MINUS`, `MULT`, `DIV`, `OPENBRACKET`, `CLOSEDBRACKET`, `NUMBER`, plus `ELSE` from your lecture grammar). Explicitly block internal sentinels (`ENDFILE`, `ERROR`) if typed manually into the input box.


* **Decouple Disk I/O from Parsing:** Keep `JFileChooser` and `Files.readString(...)` exclusively inside `MainWindow`. Both `TokenListReader.parseLines(String)` and `ScannerBridge.scanSource(String)` should accept an in-memory `String` and return `List<Token>` terminated by `ENDFILE`.


* **Follow Louden's Syntax Tree Conventions (Figure 3.9):**
* **Shapes:** `Kind.STATEMENT` nodes (`if`, `repeat`, `assign (id)`, `read (id)`, `write`) render as **rectangles**; `Kind.EXPRESSION` nodes (`op (+)`, `const (0)`, `id (x)`) render as **ovals**.


* **Edges:** `children` represent vertical sub-components owned by a construct (e.g., `if` $\rightarrow$ `[cond, thenHead, optionalElseHead]`), while `sibling` represents horizontal links between consecutive statements in a `stmt-sequence`.


* **Parentheses:** `( exp )` overrides precedence during parsing but creates **no tree node**—return the inner expression node directly.




* **Separate Child Width from Sibling Width in Layout:** In `TreeLayoutEngine`, store only the node's own block width (`max(NODE_WIDTH, childrenSpan)`) in `node.setSubtreeWidth(...)`, while returning `ownBlockWidth + SIBLING_GAP + siblingWidth` from `computeSubtreeWidth(...)`. This keeps each parent centered over its own `children` rather than drifting toward its right `sibling`.


* **Defensive File & Input Handling:** Guard against `JFileChooser` cancellation (`result != APPROVE_OPTION`), non-existent or unreadable file paths, blank text inputs, malformed comma lines, and trailing tokens after `end`.


* **Screenshot-Ready GUI:** Include a `"Fit Tree"` button (scales zoom to fit the full tree bounding box inside the viewport) and an `"Export PNG"` button so you can capture high-resolution GUI screenshots for your final LMS document.

