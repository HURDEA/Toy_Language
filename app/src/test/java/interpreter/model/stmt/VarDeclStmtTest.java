package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VarDeclStmtTest {
    private PrgState state;

    @BeforeEach
    void setUp() {
        state = PrgState.of(new NopStmt());
    }

    @Test
    void declaredVariableGetsDefaultValue() throws MyException {
        assertTrue(new VarDeclStmt("x", new IntType()).execute(state).isEmpty());

        assertEquals(new IntValue(0), state.getSymTable().lookup("x"));
    }

    @Test
    void declaredReferenceVariableGetsNullReferenceValue() throws MyException {
        new VarDeclStmt("r", new RefType(new IntType())).execute(state);

        assertEquals(new RefValue(0, new IntType()), state.getSymTable().lookup("r"));
    }

    @Test
    void redeclaredVariableThrows() throws MyException {
        new VarDeclStmt("x", new IntType()).execute(state);

        assertThrows(StatementException.class, () -> new VarDeclStmt("x", new IntType()).execute(state));
    }
}
