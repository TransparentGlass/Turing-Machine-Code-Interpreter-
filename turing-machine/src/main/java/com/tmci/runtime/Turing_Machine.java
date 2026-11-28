package com.tmci.runtime;

public class Turing_Machine {
    private cell head;
    private cell current;

    public Turing_Machine() {
        this.head = new cell();
        this.current = this.head;
    }

    public Turing_Machine(String input) {
        if (input == null || input.isEmpty()) {
            this.head = new cell();
            this.current = this.head;
            return;
        }

        this.head = new cell(input.charAt(0));
        this.current= this.head;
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
        while (now != null){
            System.out.print(now.read());
            now = now.right;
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
        return this.current = this.current.right;
    }

    public cell moveLeft(){
        return this.current = this.current.left;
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
}