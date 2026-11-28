package com.tmci.parser;

public class ConditionalNode extends ASTNode {
    public final String symbol;
    public final CommandNode command;

    public ConditionalNode(String symbol, CommandNode command, int line) {
        super(line);
        this.symbol = symbol;
        this.command = command;
    }
}
