package com.tmci.app;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.tmci.parser.ASTNode;
import com.tmci.runtime.Execute;
import com.tmci.runtime.ExecutionStatus;

public class debug extends Execute {
    private final Scanner input = new Scanner(System.in);
    private DebugStatus status = DebugStatus.RUNNING;

    public debug(List<ASTNode> statements, Map<String, Integer> labelTable,
                 String tape, String source) {
        super(statements, labelTable, tape);
    }

    public debug(List<ASTNode> statements, Map<String, Integer> labelTable,
                 String tape, int stepLimit) {
        super(statements, labelTable, tape, stepLimit);
    }

    public void start() {
        printConfiguration(getNextInstruction());

        while (status == DebugStatus.RUNNING) {
            System.out.println("[s/Enter = step | w = run | e = reset | r = stop] \n");
            String command;
            try {
                command = input.next();
            } catch (RuntimeException exception) {
                status = DebugStatus.STOPPED;
                break;
            }

            switch (command.toLowerCase()) {
                case "w":
                    try {
                        run();
                        printConfiguration(getNextInstruction());
                    } catch (RuntimeException exception) {
                        System.out.println(exception.getMessage());
                        printConfiguration(getNextInstruction());
                    }
                    break;
                case "e":
                    reset();
                    status = DebugStatus.RUNNING;
                    printConfiguration(getNextInstruction());
                    break;
                case "r":
                    status = DebugStatus.STOPPED;
                    break;
                case "s":
                case "q":
                    if (isTerminal()) {
                        System.out.println("Reset is required before executing again.");
                        break;
                    }
                    try {
                        step();
                        printConfiguration(getNextInstruction());
                    } catch (RuntimeException exception) {
                        System.out.println(exception.getMessage());
                        printConfiguration(getNextInstruction());
                    }
                    break;
                default:
                    System.out.println("Invalid command: " + command);
            }
        }
    }

    @Override
    protected void printSteps() {
        System.out.println("Steps: " + getStepCount());
    }
}

enum ActionType {
    STEP, RUN, RESET
}

enum DebugStatus {
    RUNNING, ERROR, STOPPED, IDLE
}
