package com.tmci.app;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.tmci.lexer.Token;
import com.tmci.runtime.Execute;
import com.tmci.runtime.ExecutionStatus;
import com.tmci.parser.*;;

/**
 * 
 * debug
 * 
 * import execute
 * run the while loop
 * control the execute statement
 *
 */
public class debug extends Execute {
    private Scanner input = new Scanner(System.in);
    private DebugStatus status;
    private List<ASTNode> statement;
    private String og_tape;
    private int CURRENT_STEP = 0;
    private String source;

    public debug(List<ASTNode> stmt, Map<String, Integer> labelTable, String turing_machine_data, String source) {
        super(stmt, labelTable, turing_machine_data);
        this.statement = stmt;
        this.og_tape = turing_machine_data;
        this.source = source;
    }

    public void start() {
        this.status = DebugStatus.RUNNING;
        printSteps();
        printCurrentLine();

        while (status == DebugStatus.RUNNING && super.getExecutionStatus() != ExecutionStatus.SUCCESS) {
            println("[ enter = step | w = run | e = reset | r = stop]");
            super.printResult();
            
            String input = wait_input();

            // validate
            if (!validate_input(input)) {
                continue;
            }

            // get ip from super class;
            ASTNode currentAstNode = this.statement.get(super.getIp());

            switch (input.toLowerCase()) {
                // case "q": // step
                //     step(currentAstNode);
                //     break;

                case "w": // run
                    reset();
                    println("\n---------- Run -----------");
                    super.run();
                    super.printSteps();
                    break;

                case "e": // reset
                    reset();
                    break;

                case "r": // stop
                    this.status = DebugStatus.STOPPED;
                    break;

                default:
                    step(currentAstNode);
                    break;
            }

            
        }

    }

    // private Map<String, Integer> extractTokenPerLine(){
    //     int start = 0;
    //     int current = 0;
    //     //TODO: display the instructions getting executed
    //     for (int i = 0; i < this.source.length(); i++){
            
    //     }
    // }

    private void step(ASTNode curr) {
        super.executeStatement(curr);
        println("\n");
        try{
             printCurrentLine();
        } catch (IndexOutOfBoundsException e){
            println("Tape Result:");
            printResult();
            throw super.error(super.getExecutionStatus(), "Runtime Error: Reached EOF without HALT");   
        }
       
        this.CURRENT_STEP++;
        printSteps();
    }

    private void reset() {
        super.setIp(0);
        this.CURRENT_STEP = 0;
        super.setTape(this.og_tape);
    }

    private String wait_input() {
        return input.nextLine();
    }

    private boolean validate_input(String s) {
        // if (s.length() != 1) {
        //     error("Length of input is > 1");
        //     return false;
        // }

        if (!"wer".contains(s)) {
            error("Invalid input");
            return false;
        }

        return true;
    }

    private void error(String msg) {
        System.out.println("Error: " + msg);
    }

    private void println(String msg) {
        System.out.println(msg);
    }

    protected void printCurrentLine() {
        System.out.println("Line: " + this.statement.get(super.getIp()).getLine());
    }

    @Override 
    protected void printSteps(){
        System.out.println("Step " + this.CURRENT_STEP);
    }

}

enum ActionType {
    STEP, RUN, RESET
}

enum DebugStatus {
    RUNNING, ERROR, STOPPED, IDLE
}
