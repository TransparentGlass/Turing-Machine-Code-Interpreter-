package com.tmci.parser;

public class LabelDeclNode extends ASTNode {
    public final String label;
    public final ASTNode expression;

    public LabelDeclNode(String label, ASTNode expression, int line) {
        super(line);
        this.label = label;
        this.expression = expression;
    }
}
