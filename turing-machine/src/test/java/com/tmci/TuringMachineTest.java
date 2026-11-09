package com.tmci;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.tmci.runtime.Turing_Machine;

class TuringMachineTest {

    @Test
    void defaultMachineStartsWithBlankHead() {
        Turing_Machine machine = new Turing_Machine();

        assertEquals('_', machine.read());
    }

    @Test
    void stringConstructorBuildsTapeInOrder() {
        Turing_Machine machine = new Turing_Machine("AB");

        assertEquals('A', machine.read());
        assertEquals('B', machine.moveRight().read());
        assertEquals('_', machine.moveRight().read());
    }

    @Test 
    void printInputTuringMachine(){
        Turing_Machine machine = new Turing_Machine("ab12345___");
        machine.print();
    }
}
