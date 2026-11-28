package com.tmci.runtime;

public class Turing_Machine {
    private cell head;
    private cell current;
    private int headPosition;

    public Turing_Machine() {
        this.head = new cell();
        this.current = this.head;
        this.headPosition = 0;
    }

    public Turing_Machine(String input) {
        if (input == null || input.isEmpty()) {
            this.head = new cell();
            this.current = this.head;
            this.headPosition = 0;
            return;
        }

        this.head = new cell(input.charAt(0));
        this.current= this.head;
        this.headPosition = 0;
        cell current = this.current;

        for (int i = 1; i < input.length(); i++) {
            cell next = new cell(input.charAt(i));
            current.right = next;
            next.left = current;
            current = next;
        }
    }

    public void print(){
        cell now = this.head;
        int index = 0;
        while (now != null){
            System.out.print(now.read());
            now = now.right;
            index++;
        }
        System.out.print("\n");
        printCurrentHead();
    }

    public void printCurrentHead(){
        cell now = this.head;
        while (now != null){
            if (now.equals(this.current)){
                System.out.print("^");
                break;
            }

            System.out.print(" ");
            now = now.right;
        }
   
        System.out.print("\n"); 
    }

    public cell moveRight(){
        if (this.current.right == null) {
            this.current.right = new cell();
            this.current.right.left = this.current;
        }
        this.current = this.current.right;
        this.headPosition++;
        return this.current;
    }

    public cell moveLeft(){
        if (headPosition == 0) {
            return this.current;
        }
        this.current = this.current.left;
        this.headPosition--;
        return this.current;
    }

    public char read(){
        return this.current.read();
    }

    public void write(char c){
        this.current.write(c);
    }

    public cell getHead(){
        return this.head;
    }

    public int getHeadPosition() {
        return this.headPosition;
    }
}