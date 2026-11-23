package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.type.IntType;
import interpreter.model.value.IValue;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReadHeapExpTest {
    private final IHeap heap = new MyHeap();
    private final MyDictionary<String, IValue> symTable = new MyDictionary<>();

    @Test
    void readsValueAtReferenceAddress() throws MyException {
        int address = heap.allocate(new IntValue(42));
        IExp exp = new ReadHeapExp(new ValueExp(new RefValue(address, new IntType())));

        assertEquals(new IntValue(42), exp.eval(symTable, heap));
    }

    @Test
    void rejectsNonReferenceExpression() {
        IExp exp = new ReadHeapExp(new ValueExp(new IntValue(42)));

        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }

    @Test
    void rejectsReferenceToMissingAddress() {
        IExp exp = new ReadHeapExp(new ValueExp(
                new RefValue(42, new IntType())));

        assertThrows(ExpressionException.class, () -> exp.eval(symTable, heap));
    }
}
