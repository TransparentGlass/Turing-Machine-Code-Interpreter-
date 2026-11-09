package com.tmci.parser;

import java.util.List;

public abstract class ASTNode {
    private final int line;

    protected ASTNode(int line) {
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}
