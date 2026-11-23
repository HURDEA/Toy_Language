package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class GarbageCollector {
    private GarbageCollector() {
    }

    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues) {
        return symTableValues.stream()
                .filter(RefValue.class::isInstance)
                .map(RefValue.class::cast)
                .map(RefValue::address)
                .collect(Collectors.toSet());
    }

    public static Map<Integer, IValue> unsafeGarbageCollector(Set<Integer> symTableAddr,
                                                               Map<Integer, IValue> heap) {
        return heap.entrySet().stream()
                .filter(entry -> symTableAddr.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static Set<Integer> reachableAddresses(Set<Integer> roots, Map<Integer, IValue> heap) {
        Set<Integer> reachable = new HashSet<>();
        ArrayDeque<Integer> pending = new ArrayDeque<>();
        roots.stream()
                .filter(address -> address != 0 && heap.containsKey(address))
                .forEach(pending::add);

        while (!pending.isEmpty()) {
            int address = pending.remove();
            if (!reachable.add(address)) {
                continue;
            }
            IValue value = heap.get(address);
            if (value instanceof RefValue ref
                    && ref.address() != 0
                    && heap.containsKey(ref.address())
                    && !reachable.contains(ref.address())) {
                pending.add(ref.address());
            }
        }
        return reachable;
    }

    public static Map<Integer, IValue> safeGarbageCollector(Set<Integer> symTableAddr,
                                                             Map<Integer, IValue> heap) {
        Set<Integer> reachable = reachableAddresses(symTableAddr, heap);
        return heap.entrySet().stream()
                .filter(entry -> reachable.contains(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
