package com.tmci;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.tmci.lexer.Scanner;
import com.tmci.parser.ASTNode;
import com.tmci.parser.CommandNode;
import com.tmci.parser.ConditionalNode;
import com.tmci.parser.LabelDeclNode;
import com.tmci.parser.Parser;
import com.tmci.parser.ProgramNode;
import com.tmci.runtime.Execute;
import com.tmci.runtime.Turing_Machine;
import com.tmci.runtime.cell;

class ExecuteTest {

    @Test
    void constructorCreatesBlankTapeForNullInput() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), null);

        assertEquals('_', tape(execute).read());
    }

    @Test
    void constructorCreatesTapeFromInput() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "01");

        assertEquals('0', tape(execute).read());
        assertEquals('1', tape(execute).getHead().right.read());
    }

    @Test
    void runRejectsEmptyProgram() {
        Execute execute = new Execute(List.of(), Map.of(), "");

        RuntimeException exception = assertThrows(RuntimeException.class, execute::run);

        assertEquals(
                "Runtime Error: Reached end of program without executing HALT.",
                exception.getMessage());
    }

    @Test
    void runRejectsProgramThatReachesEof() throws Exception {
        CommandNode write = command("WRITE", "1", null);
        Execute execute = new Execute(List.of(write), Map.of(), "_");

        RuntimeException exception = assertThrows(RuntimeException.class, execute::run);

        assertEquals(
                "Runtime Error: Reached end of program without executing HALT.",
                exception.getMessage());
        assertEquals('1', tape(execute).read());
    }

    @Test
    void runEnforcesMaximumExecutionSteps() {
        List<ASTNode> statements = new ArrayList<>();
        for (int i = 0; i < 10_001; i++) {
            statements.add(command("WRITE", "1", null));
        }

        Execute execute = new Execute(statements, Map.of(), "_");

        RuntimeException exception = assertThrows(RuntimeException.class, execute::run);

        assertEquals("Runtime Error: MAX STEP LIMIT REACHED", exception.getMessage());
    }

    @Test
    void executeStatementUnwrapsLabelAndExecutesItsCommand() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "_");
        LabelDeclNode labeledWrite = new LabelDeclNode("start", command("WRITE", "1", null), 1);

        invoke(execute, "executeStatement", new Class<?>[] { ASTNode.class }, labeledWrite);

        assertEquals('1', tape(execute).read());
        assertEquals(1, integerField(execute, "ip"));
    }

    @Test
    void matchingConditionalExecutesNestedCommand() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "0");
        ConditionalNode conditional = new ConditionalNode("0", command("WRITE", "1", null), 1);

        invoke(execute, "executeStatement", new Class<?>[] { ASTNode.class }, conditional);

        assertEquals('1', tape(execute).read());
        assertEquals(1, integerField(execute, "ip"));
    }

    @Test
    void nonMatchingConditionalSkipsNestedCommand() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "0");
        ConditionalNode conditional = new ConditionalNode("1", command("WRITE", "1", null), 1);

        invoke(execute, "executeStatement", new Class<?>[] { ASTNode.class }, conditional);

        assertEquals('0', tape(execute).read());
        assertEquals(1, integerField(execute, "ip"));
    }

    @Test
    void writeCommandWritesSymbolAndAdvancesInstructionPointer() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "_");

        invokeCommand(execute, "WRITE", "X", null);

        assertEquals('X', tape(execute).read());
        assertEquals(1, integerField(execute, "ip"));
    }

    @Test
    void rightAndLeftCommandsMoveTheTapeHead() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "AB");

        invokeCommand(execute, "RIGHT", null, null);
        assertEquals('B', tape(execute).read());

        invokeCommand(execute, "LEFT", null, null);
        assertEquals('A', tape(execute).read());
        assertEquals(2, integerField(execute, "ip"));
    }

    @Test
    void movingLeftFromFirstCellLeavesTheHeadWithoutACell() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "A");

        invokeCommand(execute, "LEFT", null, null);

        assertEquals('A', tape(execute).read());
        assertEquals(0, tape(execute).getHeadPosition());
    }

    @Test
    void movingRightPastLastInputCellCreatesABlankCell() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "A");

        invokeCommand(execute, "RIGHT", null, null);

        assertEquals('_', tape(execute).read());
    }

    @Test
    void unknownCommandIsRejected() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "_");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> invokeCommand(execute, "UNKNOWN", null, null));

        assertEquals("Error on executing command at 0", exception.getMessage());
    }

    @Test
    void gotoCommandJumpsToTheDeclaredLabel() throws Exception {
        Execute execute = new Execute(List.of(), Map.of("end", 3), "_");

        invokeCommand(execute, "GOTO", null, "end");

        assertEquals(3, integerField(execute, "ip"));
    }

    @Test
    void appendOneProgramAppendsToBinaryInputInTwelveSteps() throws Exception {
        Execute execute = executeAppendOneProgram("101");

        execute.run();

        assertEquals("1011", tapeContents(execute, 4));
        assertEquals(3, headPosition(execute));
        assertEquals(12, integerField(execute, "CURRENT_STEP"));
    }

    @Test
    void appendOneProgramWritesToBlankInputInThreeSteps() throws Exception {
        Execute execute = executeAppendOneProgram("");

        execute.run();

        assertEquals("1", tapeContents(execute, 1));
        assertEquals(0, headPosition(execute));
        assertEquals(3, integerField(execute, "CURRENT_STEP"));
    }

    @Test
    void haltOnTheExactFinalStepIsHaltedNotLimited() {
        Execute execute = new Execute(
                List.of(command("HALT", null, null)),
                Map.of(),
                "_",
                1);

        execute.run();

        assertEquals(com.tmci.runtime.ExecutionStatus.HALTED, execute.getStatus());
        assertEquals(1, execute.getStepCount());
    }

    @Test
    void loopingProgramAtTheLimitIsLimitReached() {
        Execute execute = new Execute(
                List.of(command("GOTO", null, "loop")),
                Map.of("loop", 0),
                "_",
                3);

        RuntimeException exception = assertThrows(RuntimeException.class, execute::run);

        assertEquals("Runtime Error: MAX STEP LIMIT REACHED", exception.getMessage());
        assertEquals(com.tmci.runtime.ExecutionStatus.LIMIT_REACHED, execute.getStatus());
        assertEquals(3, execute.getStepCount());
    }

    @Test
    void resetRestoresTapeHeadProgramCounterAndSteps() throws Exception {
        Execute execute = new Execute(
                List.of(command("RIGHT", null, null), command("HALT", null, null)),
                Map.of(),
                "A");

        execute.step();
        execute.reset();

        assertEquals(0, execute.getIp());
        assertEquals(0, execute.getStepCount());
        assertEquals(0, tape(execute).getHeadPosition());
        assertEquals('A', tape(execute).read());
        assertEquals(com.tmci.runtime.ExecutionStatus.IDLE, execute.getStatus());
    }

    @Test
    void invalidStepLimitIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Execute(List.of(), Map.of(), "_", 0));
    }

    @Test
    void writeErasesExistingSymbolWithoutShiftingTape() throws Exception {
        Execute execute = new Execute(List.of(), Map.of(), "AB");

        invokeCommand(execute, "WRITE", "_", null);

        assertEquals("_B", tapeContents(execute, 2));
    }

    @Test
    void stepAndRunProduceTheSameFinalConfiguration() throws Exception {
        String source = """
                scan: IF _ GOTO append
                RIGHT
                GOTO scan
                append: WRITE 1
                HALT
                """;
        Parser parser = new Parser(new Scanner(source).scanTokens());
        ProgramNode program = (ProgramNode) parser.parse_program();

        Execute stepped = new Execute(program.statements,
                parser.getLabelTable(), "101");
        while (!stepped.isTerminal()) {
            stepped.step();
        }

        Execute ran = new Execute(program.statements,
                parser.getLabelTable(), "101");
        ran.run();

        assertEquals(tapeContents(ran, 4), tapeContents(stepped, 4));
        assertEquals(headPosition(ran), headPosition(stepped));
        assertEquals(ran.getStepCount(), stepped.getStepCount());
    }

    private static Execute executeAppendOneProgram(String input) {
        String source = """
                scan: IF _ GOTO append
                RIGHT
                GOTO scan
                append: WRITE 1
                HALT
                """;
        ProgramNode program = (ProgramNode) new Parser(new Scanner(source).scanTokens()).parse_program();
        return new Execute(program.statements, Map.of("scan", 0, "append", 3), input);
    }

    private static String tapeContents(Execute execute, int length) throws Exception {
        StringBuilder contents = new StringBuilder();
        cell current = tape(execute).getHead();
        for (int i = 0; i < length; i++) {
            contents.append(current.read());
            current = current.right;
        }
        return contents.toString();
    }

    private static int headPosition(Execute execute) throws Exception {
        cell first = tape(execute).getHead();
        cell current = currentCell(execute);
        int position = 0;
        while (first != current) {
            first = first.right;
            position++;
        }
        return position;
    }

    private static cell currentCell(Execute execute) throws Exception {
        Field field = Turing_Machine.class.getDeclaredField("current");
        field.setAccessible(true);
        return (cell) field.get(tape(execute));
    }

    private static CommandNode command(String type, String symbol, String targetLabel) {
        return new CommandNode(type, symbol, targetLabel, 1);
    }

    private static void invokeCommand(
            Execute execute, String type, String symbol, String targetLabel) throws Exception {
        invoke(
                execute,
                "executeCommand",
                new Class<?>[] { String.class, String.class, String.class },
                type,
                symbol,
                targetLabel);
    }

    private static Object invoke(
            Execute execute, String methodName, Class<?>[] parameterTypes, Object... arguments)
            throws Exception {
        Method method = Execute.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        try {
            return method.invoke(execute, arguments);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception checkedException) {
                throw checkedException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw exception;
        }
    }

    private static Turing_Machine tape(Execute execute) throws Exception {
        Field field = Execute.class.getDeclaredField("tape");
        field.setAccessible(true);
        return (Turing_Machine) field.get(execute);
    }

    private static int integerField(Execute execute, String name) throws Exception {
        Field field = Execute.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(execute);
    }
}
