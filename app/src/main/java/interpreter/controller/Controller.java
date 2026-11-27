package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public Controller(IRepository repo) {
        this(repo, true);
    }

    public boolean isDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    public IRepository getRepo() {
        return repo;
    }


    List<PrgState> removeCompletedPrg(List<PrgState> states) {
        return states.stream().filter(PrgState::isNotCompleted).collect(Collectors.toList());
    }

    void oneStepForAllPrg(List<PrgState> states, ExecutorService executor)
            throws MyException, InterruptedException {
        for (PrgState state : states) {
            repo.logPrgStateExec(state);
        }
        List<Callable<Optional<PrgState>>> calls = states.stream()
                .map(state -> (Callable<Optional<PrgState>>) state::oneStep).toList();
        List<PrgState> children = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(calls)) {
            try {
                future.get().ifPresent(children::add);
            } catch (ExecutionException e) {
                if (e.getCause() instanceof MyException cause) {
                    throw cause;
                }
                throw new MyException("unexpected error: " + e.getCause());
            }
        }
        states.addAll(children);
        for (PrgState state : states) {
            repo.logPrgStateExec(state);
            display(state);
        }
        repo.setPrgList(states);
    }

    public void allStep() throws MyException, InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> states = removeCompletedPrg(repo.getPrgList());
            while (!states.isEmpty()) {
                collectGarbage(states);
                oneStepForAllPrg(states, executor);
                states = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    void collectGarbage(List<PrgState> states) {
        var roots = GarbageCollector.getAddrFromSymTable(states.stream()
                .flatMap(state -> state.getSymTable().toMap().values().stream()).toList());
        var heap = states.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    public void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }
}
