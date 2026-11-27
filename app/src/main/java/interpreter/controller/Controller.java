package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.repository.IRepository;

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


    public void allStep() throws MyException {
        PrgState prg = repo.getPrgList().getFirst();
        repo.logPrgStateExec(prg);
        display(prg);
        while (!prg.getExeStack().isEmpty()) {
            prg.oneStep();
            repo.logPrgStateExec(prg);
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()));
            repo.logPrgStateExec(prg);
            display(prg);
        }
    }

    public void display(PrgState state) {
        if (displayFlag) {
            System.out.println(state);
        }
    }
}
