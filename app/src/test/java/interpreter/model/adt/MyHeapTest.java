package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {
    @Test
    void allocateReturnsIncreasingAddressesStartingAtOne() {
        MyHeap heap = new MyHeap();

        assertEquals(1, heap.allocate(new IntValue(10)));
        assertEquals(2, heap.allocate(new IntValue(20)));
        assertEquals(3, heap.allocate(new IntValue(30)));
    }

    @Test
    void getAndUpdateOperateOnDefinedAddresses() throws ADTException {
        MyHeap heap = new MyHeap();
        int address = heap.allocate(new IntValue(10));

        assertEquals(new IntValue(10), heap.get(address));
        heap.update(address, new IntValue(20));
        assertEquals(new IntValue(20), heap.get(address));
    }

    @Test
    void getAndUpdateRejectMissingAddresses() {
        MyHeap heap = new MyHeap();

        assertThrows(ADTException.class, () -> heap.get(1));
        assertThrows(ADTException.class, () -> heap.update(1, new IntValue(20)));
    }

    @Test
    void replacingContentDoesNotReuseExistingAddresses() {
        MyHeap heap = new MyHeap();
        heap.setContent(Map.of(7, new IntValue(10)));

        assertEquals(8, heap.allocate(new IntValue(20)));
    }
}
