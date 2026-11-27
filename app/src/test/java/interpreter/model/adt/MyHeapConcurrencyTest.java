package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyHeapConcurrencyTest {
    @Test
    void concurrentAllocationsGetDistinctAddresses() throws Exception {
        IHeap heap = new MyHeap();
        try (var executor = Executors.newFixedThreadPool(8)) {
            var futures = IntStream.range(0, 10_000)
                    .mapToObj(i -> executor.submit(() -> heap.allocate(new IntValue(i))))
                    .toList();
            var addresses = new HashSet<Integer>();
            for (Future<Integer> future : futures) {
                addresses.add(future.get());
            }
            assertEquals(10_000, addresses.size());
        }
        assertEquals(10_000, heap.getContent().size());
    }
}