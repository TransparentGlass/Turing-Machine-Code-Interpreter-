# Design

The implementation keeps four concerns separate:

1. `lexer.Scanner` converts source text into tokens and records source lines.
2. `parser.Parser` validates the complete AST and resolves every label target.
3. `runtime.Execute` owns the program counter, step count, step limit, tape
   and execution status. Each public Step/Run operation executes one or more
   machine instructions deterministically.
4. `app.Main` loads a text file and input tape, while `app.debug` provides the
   terminal controls.

The tape is a linked sequence of `cell` objects. The head stores its current
cell and position. Right movement extends one blank cell when necessary. Left
movement stops at position 0; every LEFT at position 0 still counts as a step.

Labels are resolved to instruction-list indices during parsing. `GOTO`
changes only the program counter. `IF s GOTO label` compares the tape symbol
under the head, jumps on match, and advances on a mismatch. `WRITE`
replaces the current cell, and `_` therefore erases a symbol without shifting
the tape.

Execution counts labels and blank lines as zero steps. Every command or
matching/missing IF branch counts as one step. The step limit is checked after
execution, so HALT or an error on the final permitted step takes precedence.
