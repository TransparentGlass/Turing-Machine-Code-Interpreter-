# Turing Machine Tape Simulator

A Java command-line Turing tape simulator for the Automata Theory individual
project. It validates and executes an assembly-like program on a dynamically
expanding tape and provides Step, Run, and Reset operations.

## Features

- Lexical scanning with source-line tracking
- Recursive-descent parsing and AST construction
- Conditional instructions based on the symbol under the tape head
- Labels and `GOTO` jumps
- Tape `LEFT`, `RIGHT`, `WRITE`, `IF`, `GOTO`, and `HALT` operations
- Runtime validation for the step limit and missing `HALT`
- Interactive terminal debugger with Step, Run, and Reset controls
- JUnit 5 test coverage for the lexer, parser, runtime, and Turing-machine model

## Requirements

- Java 21 or later
- Maven 3.8 or later

## Build and test

From the repository root:

```bash
cd turing-machine
mvn test
```

Useful targeted test commands:

```bash
mvn -Dtest=ScannerTest test
mvn -Dtest=ScannerFunctionTest test
mvn -Dtest=ParserTest test
mvn -Dtest=TuringMachineTest test
mvn -Dtest=ExecuteTest test
mvn -Dtest=DebugTest test
```

## Language syntax

Commands must use uppercase keywords. Blank lines and surrounding whitespace
are allowed. Each line contains at most one instruction.

```text
LABEL: IF SYMBOL COMMAND
LABEL: COMMAND
COMMAND
GOTO LABEL
HALT
```

### Labels

Labels match `[A-Za-z][A-Za-z0-9_]*`, are case-sensitive, and must be unique.
A label may prefix an instruction on the same line.

```text
start: RIGHT
next_state: IF 1 WRITE 0
```

A label without an instruction is invalid.

### Commands

| Command | Meaning |
|---|---|
| `WRITE symbol` | Writes one character to the current tape cell |
| `LEFT` | Moves the tape head one cell left |
| `RIGHT` | Moves the tape head one cell right |
| `IF symbol COMMAND` | Executes `COMMAND` only when the tape head reads `symbol` |
| `GOTO label` | Continues execution at the named label |
| `HALT` | Stops execution successfully |

`WRITE` and `IF` use exactly one non-whitespace character as their symbol.
Quoted strings and comments are not supported.

## Example program

The following program appends `1` to the end of a binary tape:

```text
scan: IF _ GOTO append
RIGHT
GOTO scan
append: WRITE 1
HALT
```

The repository contains this example at
`turing-machine/src/test/java/com/tmci/test_turing.txt`.

## Running the application

Compile and run from `turing-machine/`:

```bash
mvn package
java -cp target/classes com.tmci.app.Main <program-file> <input-tape> [step-limit]
```

Example:

```bash
java -cp target/classes com.tmci.app.Main src/test/java/com/tmci/test_turing.txt 101 10000
```

An explicitly empty input is supported with `-`:

```bash
java -cp target/classes com.tmci.app.Main src/test/java/com/tmci/test_turing.txt - 10000
```

Running `Main` with no arguments opens interactive prompts for the program
file, input tape, and positive step limit.

The input tape must contain no whitespace. The first character is at position
0, `_` represents an existing blank cell, and other unvisited cells are blank.
The program file must be plain text.

The debugger accepts:

- `s` or `q` - step once
- `w` - run the complete program
- `e` - reset to the initial tape and instruction pointer
- `r` - stop the debugger
 
Reset is required after HALT, an error, or reaching the step limit.

## Runtime behavior

- Execution has a maximum of 10,000 steps.
- Reaching the end of the program without `HALT` raises a runtime error.
- Reaching the execution step limit raises a runtime error.
- Moving right past the final initialized cell creates a blank `_` cell.
- `LEFT` at position 0 stays at position 0 and counts as one step.
- `HALT` leaves the tape, head, and program counter on HALT.
- The program counter keeps advancing for ordinary instructions and jumps to
  a label for `GOTO`.
- After terminal status, execution is disabled until Reset.
- Input tape values are read from left to right, with the head starting on
  the first cell.

## Project structure

```text
turing-machine/
├── pom.xml
└── src/
    ├── main/java/com/tmci/
    │   ├── app/
    │   │   ├── Main.java
    │   │   └── debug.java
    │   ├── lexer/
    │   │   ├── Scanner.java
    │   │   ├── Token.java
    │   │   └── TokenType.java
    │   ├── parser/
    │   │   ├── ASTNode.java
    │   │   ├── CommandNode.java
    │   │   ├── ConditionalNode.java
    │   │   ├── LabelDeclNode.java
    │   │   ├── Parser.java
    │   │   └── ProgramNode.java
    │   └── runtime/
    │       ├── Execute.java
    │       ├── ExecutionStatus.java
    │       ├── Turing_Machine.java
    │       └── cell.java
    └── test/java/com/tmci/
        ├── DebugTest.java
        ├── ExecuteTest.java
        ├── ParserTest.java
        ├── ScannerFunctionTest.java
        ├── ScannerTest.java
        ├── TuringMachineTest.java
        └── test_turing.txt
```
