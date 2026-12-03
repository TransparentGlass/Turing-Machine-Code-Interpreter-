# Turing Machine Tape Simulator

A Java command-line simulator that scans, parses, and runs programs on a
dynamically expanding tape. Its interactive debugger supports stepping,
running, and resetting execution.

## Requirements

- Java 21 or later
- Maven 3.8 or later

## Build and test

From the repository root:

```bash
cd turing-machine
mvn test
```

## Lint

Check Java sources with Checkstyle:

```bash
mvn checkstyle:check
```

The check also runs as part of `mvn verify`.

## Run

From `turing-machine/`:

```bash
mvn package
java -cp target/classes com.tmci.app.Main <program-file> [input-tape] [step-limit]
```

Example:

```bash
java -cp target/classes com.tmci.app.Main src/test/java/com/tmci/test_turing.txt 101 10000
```

The tape defaults to empty and the step limit to 10,000. Use `-` for an empty
tape when specifying a step limit. Input tapes cannot contain whitespace.
With no arguments, the program prompts for the file, tape, and step limit.

Debugger controls: **Enter** or `q` steps once, `w` runs, `e` resets, and `r`
stops. Reset before continuing after HALT, an error, or reaching the step
limit.

## Language

Keywords must be uppercase. Blank lines and surrounding whitespace are
allowed; each line contains at most one instruction. Labels are
case-sensitive, unique, and match `[A-Za-z][A-Za-z0-9_]*`. A label can prefix
an instruction on the same line. `WRITE` takes one non-whitespace character;
`IF` checks one character and jumps to a label.

| Instruction | Behavior |
|---|---|
| `WRITE symbol` | Write to the current tape cell |
| `LEFT` / `RIGHT` | Move the tape head |
| `IF symbol GOTO label` | Jump if the current cell matches |
| `GOTO label` | Jump to a label |
| `HALT` | Stop successfully |

Quoted strings and comments are not supported. Programs that reach the end
without `HALT` fail. Moving right past the initialized tape creates a blank
`_` cell; moving left at position 0 leaves the head in place.

Example program that appends `1` to a binary tape:

```text
scan: IF _ GOTO append
RIGHT
GOTO scan
append: WRITE 1
HALT
```
