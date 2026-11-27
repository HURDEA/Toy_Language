package interpreter.model.stmt;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.RelationalExp;
import interpreter.model.exp.Relop;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WhileStmtTest {
    @Test
    void successfulConditionsReturnEmpty() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(new WhileStmt(new ValueExp(new BoolValue(true)), new NopStmt()).execute(state).isEmpty());
        assertTrue(new WhileStmt(new ValueExp(new BoolValue(false)), new NopStmt()).execute(state).isEmpty());
    }
    @Test
    void conditionFalseExecutesBodyZeroTimes() throws MyException {
        PrgState state = runLoop(0);

        assertEquals(List.of(), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("i"));
    }

    @Test
    void conditionTrueOnceExecutesBodyOnce() throws MyException {
        PrgState state = runLoop(1);

        assertEquals(List.of(new IntValue(1)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("i"));
    }

    @Test
    void conditionTrueMultipleTimesExecutesBodyEachTime() throws MyException {
        PrgState state = runLoop(3);

        assertEquals(List.of(new IntValue(3), new IntValue(2), new IntValue(1)), state.getOut().toList());
        assertEquals(new IntValue(0), state.getSymTable().lookup("i"));
    }

    @Test
    void nonBooleanConditionThrows() {
        PrgState state = PrgState.of(new NopStmt());

        assertThrows(StatementException.class,
                () -> new WhileStmt(new ValueExp(new IntValue(1)), new NopStmt()).execute(state));
    }

    private PrgState runLoop(int iterations) throws MyException {
        var decrement = new AssignStmt("i",
                new ArithExp(ArithOp.SUB, new VarExp("i"), new ValueExp(new IntValue(1))));
        IStmt loop = new WhileStmt(
                new RelationalExp(Relop.GT, new VarExp("i"), new ValueExp(new IntValue(0))),
                new CompStmt(new PrintStmt(new VarExp("i")), decrement));
        PrgState state = PrgState.of(loop);
        state.getSymTable().put("i", new IntValue(iterations));

        Controller controller = new Controller(new Repository(state), false);
        while (!state.getExeStack().isEmpty()) {
            controller.oneStep(state);
        }
        return state;
    }
}
