# Turing Machine Tape Simulator

A Java command-line simulator that scans, parses, and runs programs on a
dynamically expanding tape. It includes an interactive debugger with step,
run, and reset controls.

## Requirements

- Java 21 or later
- Maven 3.8 or later

## Build and test

From the repository root:

```bash
cd turing-machine
mvn test
```

## Run

From `turing-machine/`:

```bash
mvn package
java -cp target/classes com.tmci.app.Main <program-file> [input-tape] [step-limit]
```

For example:

```bash
java -cp target/classes com.tmci.app.Main src/test/java/com/tmci/test_turing.txt 101 10000
```

The input tape and step limit are optional. The tape defaults to empty, and
the step limit defaults to 10,000. Use `-` for an explicitly empty tape when
providing a step limit. Input tapes cannot contain whitespace. With no
arguments, the program prompts for the file, tape, and step limit.

The debugger accepts **Enter** or `q` to step, `w` to run, `e` to reset, and
`r` to stop. Reset before continuing after HALT, an error, or the step limit.

## Language

Keywords must be uppercase. Blank lines and surrounding whitespace are
allowed; each line can contain only one instruction. `WRITE` and `IF` take
one non-whitespace character. Labels are case-sensitive, unique, and must
match `[A-Za-z][A-Za-z0-9_]*`. A label can prefix an instruction on the same
line.

| Instruction | Behavior |
|---|---|
| `WRITE symbol` | Write a symbol to the current cell |
| `LEFT` / `RIGHT` | Move the tape head |
| `IF symbol GOTO label` | Jump if the current cell contains the symbol |
| `GOTO label` | Jump to a label |
| `HALT` | Stop successfully |

Quoted strings and comments are not supported. Programs that reach the end
without `HALT` fail. Moving right beyond the tape creates a blank `_` cell;
moving left at position 0 leaves the head in place.

Example: append `1` to a binary tape.

```text
scan: IF _ GOTO append
RIGHT
GOTO scan
append: WRITE 1
HALT
```
