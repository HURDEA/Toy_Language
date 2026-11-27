package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValueExp;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);
    }

    @Test
    void allocatesHeapValueAndUpdatesVariable() throws MyException {
        assertTrue(new NewStmt("r", new ValueExp(new IntValue(20))).execute(state).isEmpty());

        assertEquals(new RefValue(1, new IntType()), state.getSymTable().lookup("r"));
        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void rejectsUndeclaredVariable() {
        assertThrows(StatementException.class,
                () -> new NewStmt("missing", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void rejectsNonReferenceVariable() throws MyException {
        new VarDeclStmt("n", new IntType()).execute(state);

        assertThrows(StatementException.class,
                () -> new NewStmt("n", new ValueExp(new IntValue(1))).execute(state));
    }

    @Test
    void rejectsValueWithMismatchedType() {
        assertThrows(StatementException.class,
                () -> new NewStmt("r", new ValueExp(new BoolValue(true))).execute(state));
    }
}
