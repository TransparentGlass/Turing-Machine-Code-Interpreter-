package com.tmci.runtime;

public class cell {
    public cell left;
    public cell right;
    private char data = '_';

    public cell(char c) {
        data = c;
    }

    public cell() {
    }

    public void write(char c) {
        this.data = c;
    }

    public char read() {
        return this.data;
    }
}
