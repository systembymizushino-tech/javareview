# Round 1: a harness artifact, not a measurement

Run 2026-12-13, gemini-3.5-flash-lite, 3 attempts per problem, code requested as JSON (`{"code": "..."}` with a
response schema). Raw result: 18 of 30 solutions passed every test; 10 did not compile.

**The compile failures were caused by the output format, not by Java mistakes.** Nine of the ten reported their
first error on line 1:

- In JSON mode the model returned most files with **no line breaks at all** (`P04/a1`: 507 characters, 0 lines).
  Java tolerates that, until the first `//` comment, which then swallows the rest of the file. P04 a2 compiled only
  because it happened to contain no comments.
- In the CSV solutions, escape sequences were decoded twice: the model wrote `'\n'` inside the JSON string, the JSON
  decoder turned it into a real line break, and the Java compiler then saw a line break inside a character literal.

Fix: request a plain-text reply with one fenced ```java block and extract it (`tools/generate.py`). All 30 solutions
were regenerated as round 2, which is the measurement used in the review. These files are kept in
`generated/gemini-3.5-flash-lite-r1-json/` as the record of the artifact.

The same lesson appeared in the reasoning-traces project, where a response schema let the model drop the text of
its edits: structured output formats can corrupt or remove exactly the content being evaluated, so the first
failures of any new harness have to be read before they are counted.
