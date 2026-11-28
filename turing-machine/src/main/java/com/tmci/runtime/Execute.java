package com.tmci.runtime;

import java.util.List;
import java.util.Map;

import com.tmci.parser.ASTNode;
import com.tmci.parser.CommandNode;
import com.tmci.parser.ConditionalNode;
import com.tmci.parser.LabelDeclNode;

public class Execute {
    public static final int DEFAULT_STEP_LIMIT = 10_000;
    private int maxExecutionSteps;
    private int ip = 0;
    private int CURRENT_STEP = 0;
    private Map<String, Integer> labelTable;
    private List<ASTNode> statements;
    private ExecutionStatus status = ExecutionStatus.IDLE;
    private Turing_Machine tape;
    private final String originalTape;

    public Execute(List<ASTNode> stmt, Map<String, Integer> labelTable, String turing_machine_data) {
        this(stmt, labelTable, turing_machine_data, DEFAULT_STEP_LIMIT);
    }

    public Execute(List<ASTNode> stmt, Map<String, Integer> labelTable,
                   String turing_machine_data, int stepLimit) {
        if (stepLimit <= 0) {
            throw new IllegalArgumentException("Step limit must be a positive integer.");
        }
        this.labelTable = labelTable;
        this.statements = stmt;
        this.maxExecutionSteps = stepLimit;
        this.originalTape = turing_machine_data == null ? "" : turing_machine_data;
        this.tape = new Turing_Machine(originalTape);
        this.status = ExecutionStatus.IDLE;
    }

    public void run() {
        if (isTerminal()) {
            throw error(ExecutionStatus.ERROR,
                    "Reset is required before execution after a terminal status.");
        }
        this.status = ExecutionStatus.RUNNING;

        while (status == ExecutionStatus.RUNNING) {
            if (ip >= this.statements.size()) {
                throw error(ExecutionStatus.ERROR, "Runtime Error: Reached end of program without executing HALT.");
            }
            step();
        }
    }

    public void step() {
        if (isTerminal()) {
            throw error(ExecutionStatus.ERROR,
                    "Reset is required before execution after a terminal status.");
        }
        if (status == ExecutionStatus.IDLE) {
            status = ExecutionStatus.RUNNING;
        }
        if (ip >= statements.size()) {
            throw error(ExecutionStatus.ERROR,
                    "Runtime Error: Reached end of program without executing HALT.");
        }

        ASTNode currAstNode = statements.get(ip);
        executeStatement(currAstNode);
        CURRENT_STEP++;

        if (status == ExecutionStatus.SUCCESS || status == ExecutionStatus.HALTED) {
            status = ExecutionStatus.HALTED;
        } else if (CURRENT_STEP >= maxExecutionSteps) {
            throw error(ExecutionStatus.LIMIT_REACHED,
                    "Runtime Error: MAX STEP LIMIT REACHED");
        }
    }

    public void reset() {
        ip = 0;
        CURRENT_STEP = 0;
        tape = new Turing_Machine(originalTape);
        status = ExecutionStatus.IDLE;
    }



    protected void executeStatement(ASTNode node) {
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
                status = ExecutionStatus.HALTED;
                break;

            default:
                throw new RuntimeException("Error on executing command at " + this.ip);

        }

    }

    private int getSteps(){
        return this.CURRENT_STEP;
    }

    protected void printResult() {
        this.tape.print();
    }

    protected void printSteps(){
        System.out.println("Total of: " + getSteps() + " steps");
    }

    protected void setExecutionStatus(ExecutionStatus s){
        this.status = s;
    }

    protected ExecutionStatus getExecutionStatus(){
        return this.status;
    }

    protected void setIp(int ip){
        this.ip = ip;
    }

    protected void setTape(String tape){
        this.tape = new Turing_Machine(tape);
    }

    public boolean isTerminal() {
        return status == ExecutionStatus.HALTED
                || status == ExecutionStatus.SUCCESS
                || status == ExecutionStatus.ERROR
                || status == ExecutionStatus.LIMIT_REACHED;
    }

    public ExecutionStatus getStatus() {
        if (status == ExecutionStatus.SUCCESS) {
            return ExecutionStatus.HALTED;
        }
        return status;
    }

    public int getIp() {
        return ip;
    }

    public int getStepCount() {
        return CURRENT_STEP;
    }

    public int getStepLimit() {
        return maxExecutionSteps;
    }

    public void setStepLimit(int stepLimit) {
        if (stepLimit <= 0) {
            throw new IllegalArgumentException("Step limit must be a positive integer.");
        }
        if (CURRENT_STEP != 0) {
            throw new IllegalStateException("Reset before changing the step limit.");
        }
        maxExecutionSteps = stepLimit;
    }

    public Turing_Machine getTape() {
        return tape;
    }

    public void printConfiguration(ASTNode nextInstruction) {
        
        if (nextInstruction != null) {
            System.out.println("Next instruction line: " + nextInstruction.getLine());
        } else {
            System.out.println("Next instruction: none");
        }
        
        System.out.println("Steps: " + CURRENT_STEP + "\n");
        tape.print();
    }

    public ASTNode getNextInstruction() {
        if (ip >= 0 && ip < statements.size()) {
            return statements.get(ip);
        }
        return null;
    }

    protected RuntimeException error(ExecutionStatus status, String msg) {
        this.status = status;
        return new RuntimeException(msg);
    }
}

