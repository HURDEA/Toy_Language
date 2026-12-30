package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thens, IStmt elses) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        IValue val = cond.eval(state.getSymTable(), state.getHeap());
        if (!(val instanceof BoolValue(boolean b))) {
            throw new StatementException("conditional expression is not a boolean");
        }
        if (b) {
            state.getExeStack().push(thens);
        } else {
            state.getExeStack().push(elses);
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typecheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!cond.typecheck(typeEnv).equals(new BoolType()))
            throw new TypeCheckException("conditional expression is not a boolean");
        thens.typecheck(typeEnv.copy());
        elses.typecheck(typeEnv.copy());
        return typeEnv;
    }

    @Override
    public String toString() {
        return "(IF(" + cond + ") THEN(" + thens + ") ELSE(" + elses + "))";
    }
}
