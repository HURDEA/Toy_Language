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

class WriteHeapStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() throws MyException {
        state = PrgState.of(new NopStmt());
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);
        new NewStmt("r", new ValueExp(new IntValue(10))).execute(state);
    }

    @Test
    void updatesReferencedHeapLocation() throws MyException {
        assertTrue(new WriteHeapStmt("r", new ValueExp(new IntValue(20))).execute(state).isEmpty());

        assertEquals(new IntValue(20), state.getHeap().get(1));
    }

    @Test
    void rejectsUndeclaredVariable() {
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("missing", new ValueExp(new IntValue(20))).execute(state));
    }

    @Test
    void rejectsNonReferenceVariable() throws MyException {
        new VarDeclStmt("n", new IntType()).execute(state);

        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("n", new ValueExp(new IntValue(20))).execute(state));
    }

    @Test
    void rejectsReferenceToMissingAddress() {
        state.getSymTable().put("missingAddress", new RefValue(99, new IntType()));

        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("missingAddress", new ValueExp(new IntValue(20))).execute(state));
    }

    @Test
    void rejectsValueWithMismatchedType() {
        assertThrows(StatementException.class,
                () -> new WriteHeapStmt("r", new ValueExp(new BoolValue(true))).execute(state));
    }
}
