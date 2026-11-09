package com.tmci.runtime;

import java.util.List;
import java.util.Map;

import com.tmci.parser.ASTNode;
import com.tmci.parser.CommandNode;
import com.tmci.parser.ConditionalNode;
import com.tmci.parser.LabelDeclNode;

public class Execute {

    /*
     *
     * TODO: execute feature after parsing and scanning.
     * TODO: Execution step limit of 10,000 steps
     * TODO: Test cases for execute reached EOF without HALT
     */

    private int MAX_EXECUTION_STEPS = 10000;
    private int ip = 0;
    private int CURRENT_STEP = 0;
    private Map<String, Integer> labelTable;
    private List<ASTNode> statements;
    private ExecutionStatus status = ExecutionStatus.IDLE;
    private Turing_Machine tape;

    public Execute(List<ASTNode> stmt, Map<String, Integer> labelTable, String turing_machine_data) {
        this.labelTable = labelTable;
        this.statements = stmt;
        this.tape = new Turing_Machine(turing_machine_data);
    }

    public void run() {
        this.status = ExecutionStatus.RUNNING;

        while (status == ExecutionStatus.RUNNING) {
            if (ip >= statements.size()) {
                throw error(ExecutionStatus.ERROR, "Runtime Error: Reached end of program without executing HALT.");
            }

            ASTNode currAstNode = statements.get(ip);

            executeStatement(currAstNode);
            CURRENT_STEP++;

            // 3. Check step limit AFTER execution so HALT on exact limit step takes
            // precedence
            if (status == ExecutionStatus.RUNNING && CURRENT_STEP >= MAX_EXECUTION_STEPS) {
                throw error(ExecutionStatus.LIMIT_REACHED, "Runtime Error: MAX STEP LIMIT REACHED");
            }
        }
    }

    private RuntimeException error(ExecutionStatus status, String msg) {
        this.status = status;
        return new RuntimeException(msg);
    }

    private void executeStatement(ASTNode node) {
        if (node instanceof LabelDeclNode labelDeclNode) {
            node = labelDeclNode.expression;
        }

        if (node instanceof ConditionalNode conditionalNode) {
            char currentTapeSymbol = tape.read();
            char expectedSymbol = conditionalNode.symbol.charAt(0);

            if (currentTapeSymbol == expectedSymbol) {
                // Condition passed: execute the nested command
                executeStatement(conditionalNode.command);
            } else {
                // Condition failed: skip command and advance program counter
                ip++;
            }
        }

        else if (node instanceof CommandNode commandNode) {
            executeCommand(commandNode.commandType, commandNode.symbol, commandNode.targetLabel);
        }
    }

    private void executeCommand(String commandType, String symbol, String targetLabel) {
        // check which command
        switch (commandType) {
            case "WRITE":
                tape.write(symbol.charAt(0));
                ip++;
                break;

            case "LEFT":
                tape.moveLeft();
                ip++;
                break;

            case "RIGHT":
                tape.moveRight();
                ip++;
                break;

            case "GOTO":
                this.ip = labelTable.get(targetLabel);
                break;

            case "HALT":
                status = ExecutionStatus.SUCCESS;
                break;

            default:
                throw new RuntimeException("Error on executing command at " + this.ip);

        }

    }
}

enum ExecutionStatus {
    RUNNING, ERROR, SUCCESS, LIMIT_REACHED, IDLE
}
