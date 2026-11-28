# Test Record

Actual results below were recorded from the Maven JUnit suite. Full suite:
84 tests, 0 failures, 0 errors.

| Test area | Program/input | Expected | Actual | Result |
|---|---|---|---|---|
| Immediate HALT | `HALT` / `A` | HALTED, 1 step | HALTED, 1 step | Pass |
| Example 101 | example / `101` | HALTED, 1011, head 3, 12 steps | HALTED, 1011, head 3, 12 steps | Pass |
| Example empty | example / empty | HALTED, 1, head 0, 3 steps | HALTED, 1, head 0, 3 steps | Pass |
| LEFT boundary | `LEFT` / `A` | stay at head 0, count step | head 0, count step | Pass |
| RIGHT beyond input | `RIGHT` | head 1 reads `_` | head 1 reads `_` | Pass |
| Untouched cells | `RIGHT RIGHT` / `A` | blank `_` cells | `_` | Pass |
| Replace symbol | `WRITE X` / `A` | `X` | `X` | Pass |
| Erase symbol | `WRITE _` / `AB` | `_B`, no shifting | `_B` | Pass |
| IF true | `IF 0 GOTO end` / `0` | jump to end | jump to end | Pass |
| IF false | `IF 1 GOTO end` / `0` | advance normally | advance normally | Pass |
| Forward GOTO | `GOTO end` with later label | jump forward | forward index used | Pass |
| Backward GOTO | loop label and GOTO loop | jump backward | backward index used | Pass |
| Nonbinary/case | IF A vs a | symbols differ | case-sensitive mismatch | Pass |
| Reset | execute RIGHT, then Reset | tape A, head 0, IP 0, 0 steps | restored | Pass |
| Step/Run equality | example / `101` | same tape, head, step count | identical | Pass |
| Limit exact HALT | `HALT`, limit 1 | HALTED | HALTED, 1 step | Pass |
| Loop limit | `loop: GOTO loop`, limit 3 | LIMIT REACHED, 3 steps | LIMIT REACHED, 3 steps | Pass |
| EOF | `WRITE 1`, no HALT | runtime ERROR | runtime ERROR, tape preserved | Pass |
| Empty program | blank text | validation error | validation error | Pass |
| Invalid step limit | limit 0 | validation error | validation error | Pass |
| Whitespace in input | `1 01` | validation error | validation error | Pass |
| Label-only line | `start:` | validation error | validation error | Pass |
| Duplicate label | `start: HALT` twice | duplicate-label error | duplicate-label error | Pass |
| Undefined target | `GOTO missing` | undefined-target error | undefined-target error | Pass |
| Unknown command | `JUMP` | unknown-command error | unknown-command error | Pass |
| Wrong argument count | `WRITE 1 0` | wrong-count error | wrong-count error | Pass |
