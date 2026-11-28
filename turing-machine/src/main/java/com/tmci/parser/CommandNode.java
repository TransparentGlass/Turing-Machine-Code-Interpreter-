package com.tmci.parser;

public class CommandNode extends ASTNode {
    public final String commandType;
    public final String symbol;
    public final String targetLabel;

    public CommandNode(String commandType, String symbol, String targetLabel, int line) {
        super(line);
        this.commandType = commandType;
        this.symbol = symbol;
        this.targetLabel = targetLabel;
    }
}
