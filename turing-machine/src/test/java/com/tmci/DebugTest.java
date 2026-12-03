package com.tmci;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.tmci.app.debug;
import com.tmci.parser.ASTNode;
import com.tmci.parser.CommandNode;

class DebugTest {

    private final PrintStream originalOut = System.out;
    private final java.io.InputStream originalIn = System.in;
    private ByteArrayOutputStream output;

    @BeforeEach
    void redirectConsole() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void restoreConsole() {
        System.setOut(originalOut);
        System.setIn(originalIn);
    }

    @Test
    void stepCommandExecutesOneStatementAndPrintsCurrentLine() {
        setInput("\n r");
        debug debugger = debugger(List.of(command("WRITE", "X"), command("HALT", null)), "A");

        debugger.start();

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Next instruction line: 1"));
        assertTrue(console.contains("X"));
    }

    @Test
    void resetCommandRestoresOriginalTapeBeforeNextStep() {
        setInput("q e q r");
        debug debugger = debugger(List.of(command("WRITE", "X"), command("HALT", null)), "A");

        debugger.start();

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Next instruction line: 1"));
        assertTrue(console.contains("A"));
    }

    @Test
    void runCommandExecutesProgramUntilHalt() {
        setInput("w r");
        debug debugger = debugger(List.of(command("HALT", null)), "A");

        debugger.start();

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("A"));
        assertTrue(console.contains("Steps: 0"));
    }

    @Test
    void invalidCommandPrintsErrorAndAllowsAnotherCommand() {
        setInput("invalid r");
        debug debugger = debugger(List.of(command("WRITE", "X"), command("HALT", null)), "A");

        debugger.start();

        String console = output.toString(StandardCharsets.UTF_8);
        assertTrue(console.contains("Invalid command: invalid"));
    }

    private void setInput(String commands) {
        System.setIn(new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)));
    }

    private debug debugger(List<ASTNode> statements, String tape) {
        return new debug(statements, Map.of(), tape, null);
    }

    private CommandNode command(String type, String symbol) {
        return new CommandNode(type, symbol, null, 1);
    }
}
