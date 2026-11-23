package com.tmci.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import com.tmci.lexer.Scanner;
import com.tmci.lexer.Token;
import com.tmci.parser.Parser;
import com.tmci.parser.ProgramNode;
import com.tmci.parser.ASTNode;
import com.tmci.runtime.Execute;

public class Main {
    static boolean hadError = false;
    static String tape_data;
    static String path = "D:\\Glass\\CSS\\3rd year\\CSCC 15\\TMCI\\Turing-Machine-Code-Interpreter-\\turing-machine\\src\\test\\java\\com\\tmci\\test_turing.txt";

    public static void main(String[] args) throws IOException {
        tape_data = "101";
        String code = getSourceCode(path);
        // runFile(code);
        runDebug(code);
    }

    private static void runFile(String path) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        run(new String(bytes, Charset.defaultCharset()));
        if (hadError)
            System.exit(65);
    }

    private static void run(String source) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        ProgramNode programNode = (ProgramNode) parser.parse_program();
        List<ASTNode> nodes = programNode.statements;

        Execute exec = new Execute(nodes, parser.getLabelTable(), "1".repeat(3332));
        exec.run();

    }

    private static void runDebug(String source) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        ProgramNode programNode = (ProgramNode) parser.parse_program();
        List<ASTNode> nodes = programNode.statements;

        debug debug = new debug(nodes, parser.getLabelTable(), tape_data, source);
        debug.start();
    }

    static void error(int line, String message) {
        report(line, "", message);
    }
    static String getSourceCode(String path) throws IOException{
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        return new String(bytes);
    }

    private static void report(int line, String where,
            String message) {
        System.err.println(
                "[line " + line + "] Error" + where + ": " + message);
        hadError = true;
    }
}