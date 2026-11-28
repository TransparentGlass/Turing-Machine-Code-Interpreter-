package com.tmci.parser;

import java.util.List;

public class ProgramNode extends ASTNode {
    public final List<ASTNode> statements;

    public ProgramNode(List<ASTNode> statements, int line) {
        super(line);
        this.statements = statements;
    }
    
}