package com.tmci.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.tmci.lexer.Scanner;
import com.tmci.lexer.Token;
import com.tmci.parser.ASTNode;
import com.tmci.parser.Parser;
import com.tmci.parser.ProgramNode;

public class Main {
    public static void main(String[] args) {
        try {
            RunConfiguration configuration = resolveConfiguration(args);
            String source = Files.readString(Path.of(configuration.programFile),
                    StandardCharsets.UTF_8);

            
            com.tmci.lexer.Scanner scanner = new com.tmci.lexer.Scanner(source);
            List<Token> tokens = scanner.scanTokens();
            
            Parser parser = new Parser(tokens);
            ProgramNode program = (ProgramNode) parser.parse_program();

            debug debugger = new debug(
                    program.statements,
                    parser.getLabelTable(),
                    configuration.inputTape,
                    configuration.stepLimit);
            debugger.start();
        } catch (RuntimeException | IOException exception) {
            System.err.println("Error: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static RunConfiguration resolveConfiguration(String[] args) {
        if (args.length >= 1) {
            String programFile = args[0];
            String inputTape = args.length >= 2 ? args[1] : "";
            if (inputTape.equals("-")) {
                inputTape = "";
            }
            int stepLimit = args.length >= 3
                    ? parseStepLimit(args[2])
                    : com.tmci.runtime.Execute.DEFAULT_STEP_LIMIT;
            validateInputTape(inputTape);
            return new RunConfiguration(programFile, inputTape, stepLimit);
        }

        java.util.Scanner input = new java.util.Scanner(System.in);
        System.out.print("Program file: ");
        String programFile = input.nextLine().trim();
        if (programFile.isEmpty()) {
            throw new IllegalArgumentException("Program file is required.");
        }
        System.out.print("Input tape (enter for explicitly empty): ");
        String inputTape = input.nextLine();
        validateInputTape(inputTape);
        System.out.print("Step limit (default 10000): ");
        String limitText = input.nextLine().trim();
        int stepLimit = limitText.isEmpty()
                ? com.tmci.runtime.Execute.DEFAULT_STEP_LIMIT
                : parseStepLimit(limitText);
        return new RunConfiguration(programFile, inputTape, stepLimit);
    }

    private static int parseStepLimit(String text) {
        try {
            int value = Integer.parseInt(text);
            if (value <= 0) {
                throw new IllegalArgumentException(
                        "Step limit must be a positive integer.");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Step limit must be a positive integer.");
        }
    }

    private static void validateInputTape(String tape) {
        for (int i = 0; i < tape.length(); i++) {
            char symbol = tape.charAt(i);
            if (Character.isWhitespace(symbol)) {
                throw new IllegalArgumentException(
                        "Input tape may not contain whitespace.");
            }
        }
    }

    private record RunConfiguration(
            String programFile,
            String inputTape,
            int stepLimit) {
    }
}
