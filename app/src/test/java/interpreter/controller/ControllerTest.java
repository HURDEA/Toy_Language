package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ControllerTest {
    @TempDir
    Path tempDir;

    private PrgState run(IStmt program) throws MyException {
        PrgState state = PrgState.of(program);
        String logPath = tempDir.resolve("test_log.txt").toString();
        new Controller(new Repository(state, logPath), false).allStep();
        return state;
    }

    @Test
    void example1PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX1);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void example2PrintsEighteen() throws MyException {
        PrgState state = run(Examples.EX2);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(18), state.getOut().get(0));
    }

    @Test
    void example3PrintsTwo() throws MyException {
        PrgState state = run(Examples.EX3);

        assertTrue(state.getExeStack().isEmpty());
        assertEquals(1, state.getOut().size());
        assertEquals(new IntValue(2), state.getOut().get(0));
    }

    @Test
    void oneStepOnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        Controller controller = new Controller(new Repository(state), false);

        assertThrows(StatementException.class, () -> controller.oneStep(state));
    }

    @Test
    void fileExampleReadsBothNumbersAndClosesTheFile() throws IOException, MyException {
        Path input = tempDir.resolve("test.in");
        Files.writeString(input, "15\n50\n");

        PrgState state = run(Examples.fileExample(input.toString()));

        assertEquals(List.of(new IntValue(15), new IntValue(50)), state.getOut().toList());
        assertTrue(state.getFileTable().toMap().isEmpty());
    }

    @Test
    void example5PrintsTheSmallerValue() throws MyException {
        PrgState state = run(Examples.EX5);

        assertEquals(List.of(new IntValue(5)), state.getOut().toList());
    }

    @Test
    void example6PrintsReferencesAndRetainsTheirHeapValues() throws MyException {
        PrgState state = run(Examples.EX6);

        assertEquals(List.of(new RefValue(1, new IntType()),
                new RefValue(2, new RefType(new IntType()))), state.getOut().toList());
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
    }

    @Test
    void example7ReadsHeapValues() throws MyException {
        PrgState state = run(Examples.EX7);

        assertEquals(List.of(new IntValue(20), new IntValue(25)), state.getOut().toList());
    }

    @Test
    void example8WritesAndReadsHeapValue() throws MyException {
        PrgState state = run(Examples.EX8);

        assertEquals(List.of(new IntValue(20), new IntValue(35)), state.getOut().toList());
        assertEquals(new IntValue(30), state.getHeap().get(1));
    }

    @Test
    void example9PrintsTheOriginalTransitiveHeapValue() throws MyException {
        PrgState state = run(Examples.EX9);

        assertEquals(List.of(new IntValue(20)), state.getOut().toList());
        assertEquals(new RefValue(3, new IntType()), state.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), state.getHeap().get(2));
        assertEquals(new IntValue(20), state.getHeap().get(1));
        assertEquals(new IntValue(30), state.getHeap().get(3));
    }

    @Test
    void example10CountsDownWithWhileLoop() throws MyException {
        PrgState state = run(Examples.EX10);

        assertEquals(List.of(new IntValue(4), new IntValue(3), new IntValue(2),
                new IntValue(1), new IntValue(0)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("v"));
    }

    @Test
    void logContainsTheFourStateSectionsInOrder() throws MyException, IOException {
        run(Examples.EX1);

        String log = Files.readString(tempDir.resolve("test_log.txt"));
        int executionStack = log.indexOf("ExeStack:\n");
        int symbolTable = log.indexOf("SymTable:\n");
        int output = log.indexOf("Out:\n");
        int fileTable = log.indexOf("FileTable:\n");

        assertTrue(0 <= executionStack && executionStack < symbolTable);
        assertTrue(symbolTable < output && output < fileTable);
    }
}
