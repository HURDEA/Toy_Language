package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.*;
import interpreter.model.stmt.*;
import interpreter.model.type.*;
import interpreter.model.value.*;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TypeCheckerTest {
    private static final IExp INT = new ValueExp(new IntValue(1));
    private static final IExp BOOL = new ValueExp(new BoolValue(true));
    private static final IExp STRING = new ValueExp(new StringValue("test.in"));

    private IDictionary<String, IType> env() {
        return new MyDictionary<>();
    }

    private void rejects(IStmt stmt) {
        assertThrows(TypeCheckException.class, () -> stmt.typecheck(env()), stmt.toString());
    }

    private void rejects(IExp exp, IDictionary<String, IType> types) {
        assertThrows(TypeCheckException.class, () -> exp.typecheck(types), exp.toString());
    }

    @Test
    void allWellTypedExamplesAreAccepted() {
        var examples = List.of(Examples.EX1, Examples.EX2, Examples.EX3, Examples.EX4, Examples.EX5,
                Examples.EX6, Examples.EX7, Examples.EX8, Examples.EX9, Examples.EX10, Examples.EX11);
        for (int i = 0; i < examples.size(); i++) {
            IStmt program = examples.get(i);
            assertDoesNotThrow(() -> program.typecheck(env()), "example " + (i + 1));
        }
    }

    @Test
    void illTypedExamplesAreRejected() {
        rejects(Examples.EX_ILL1);
        rejects(Examples.EX_ILL2);
    }

    @Test
    void literalsVariablesAndNestedReferencesHaveTheirDeclaredTypes() throws MyException {
        var types = env();
        types.put("v", new IntType());
        types.put("p", new RefType(new RefType(new IntType())));
        assertEquals(new IntType(), INT.typecheck(types));
        assertEquals(new BoolType(), BOOL.typecheck(types));
        assertEquals(new StringType(), STRING.typecheck(types));
        assertEquals(new IntType(), new VarExp("v").typecheck(types));
        assertEquals(new RefType(new IntType()), new ReadHeapExp(new VarExp("p")).typecheck(types));
        assertEquals(new IntType(), new ReadHeapExp(new ReadHeapExp(new VarExp("p"))).typecheck(types));
        rejects(new VarExp("missing"), types);
        rejects(new ReadHeapExp(INT), types);
    }

    @Test
    void operatorsCheckBothOperandsAndReturnCorrectType() throws MyException {
        var types = env();
        for (ArithOp op : ArithOp.values()) {
            assertEquals(new IntType(), new ArithExp(op, INT, INT).typecheck(types));
            rejects(new ArithExp(op, BOOL, INT), types);
            rejects(new ArithExp(op, INT, BOOL), types);
        }
        for (LogicOp op : LogicOp.values()) {
            assertEquals(new BoolType(), new LogicExp(op, BOOL, BOOL).typecheck(types));
            rejects(new LogicExp(op, INT, BOOL), types);
            rejects(new LogicExp(op, BOOL, INT), types);
        }
        for (Relop op : Relop.values()) {
            assertEquals(new BoolType(), new RelationalExp(op, INT, INT).typecheck(types));
            rejects(new RelationalExp(op, BOOL, INT), types);
            rejects(new RelationalExp(op, INT, BOOL), types);
        }
    }

    @Test
    void declarationsAssignmentsAndPrintAreCheckedInSequence() throws MyException {
        var types = env();
        new CompStmt(new VarDeclStmt("x", new IntType()),
                new CompStmt(new AssignStmt("x", INT), new PrintStmt(new VarExp("x")))).typecheck(types);
        assertEquals(new IntType(), types.lookup("x"));
        rejects(new AssignStmt("missing", INT));
        rejects(new CompStmt(new VarDeclStmt("x", new IntType()), new AssignStmt("x", BOOL)));
        rejects(new CompStmt(new VarDeclStmt("x", new IntType()), new VarDeclStmt("x", new BoolType())));
        rejects(new PrintStmt(new VarExp("missing")));
        assertDoesNotThrow(() -> new NopStmt().typecheck(env()));
    }

    @Test
    void ifChecksConditionAndBothBranchesWithoutLeakingDeclarations() throws MyException {
        rejects(new IfStmt(INT, new NopStmt(), new NopStmt()));
        rejects(new IfStmt(BOOL, new PrintStmt(new VarExp("missing")), new NopStmt()));
        rejects(new IfStmt(BOOL, new NopStmt(), new PrintStmt(new VarExp("missing"))));
        rejects(new IfStmt(BOOL, new VarDeclStmt("x", new IntType()), new PrintStmt(new VarExp("x"))));
        rejects(new CompStmt(new IfStmt(BOOL, new VarDeclStmt("x", new IntType()), new NopStmt()),
                new PrintStmt(new VarExp("x"))));
        var types = env();
        types.put("outer", new IntType());
        new IfStmt(BOOL, new AssignStmt("outer", INT), new PrintStmt(new VarExp("outer"))).typecheck(types);
        assertEquals(new IntType(), types.lookup("outer"));
    }

    @Test
    void whileAndForkCheckBodiesInIsolatedScopes() throws MyException {
        rejects(new WhileStmt(INT, new NopStmt()));
        rejects(new WhileStmt(BOOL, new PrintStmt(new VarExp("missing"))));
        rejects(new ForkStmt(new PrintStmt(new VarExp("missing"))));
        rejects(new CompStmt(new WhileStmt(BOOL, new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x"))));
        rejects(new CompStmt(new ForkStmt(new VarDeclStmt("x", new IntType())),
                new PrintStmt(new VarExp("x"))));
        var types = env();
        types.put("outer", new IntType());
        new WhileStmt(BOOL, new AssignStmt("outer", INT)).typecheck(types);
        new ForkStmt(new PrintStmt(new VarExp("outer"))).typecheck(types);
        assertEquals(new IntType(), types.lookup("outer"));
    }

    @Test
    void heapOperationsRequireMatchingReferenceTypes() {
        assertDoesNotThrow(() -> new CompStmt(new VarDeclStmt("p", new RefType(new IntType())),
                new CompStmt(new NewStmt("p", INT), new WriteHeapStmt("p", INT))).typecheck(env()));
        rejects(new NewStmt("missing", INT));
        rejects(new WriteHeapStmt("missing", INT));
        rejects(new CompStmt(new VarDeclStmt("x", new IntType()), new NewStmt("x", INT)));
        rejects(new CompStmt(new VarDeclStmt("x", new IntType()), new WriteHeapStmt("x", INT)));
        rejects(new CompStmt(new VarDeclStmt("p", new RefType(new IntType())), new NewStmt("p", BOOL)));
        rejects(new CompStmt(new VarDeclStmt("p", new RefType(new IntType())), new WriteHeapStmt("p", BOOL)));
        rejects(new CompStmt(new VarDeclStmt("p", new RefType(new RefType(new IntType()))), new NewStmt("p", INT)));
    }

    @Test
    void fileOperationsRequireStringNamesAndIntegerDestination() {
        assertDoesNotThrow(() -> new CompStmt(new VarDeclStmt("n", new IntType()),
                new CompStmt(new OpenRFileStmt(STRING),
                        new CompStmt(new ReadFileStmt(STRING, "n"), new CloseRFileStmt(STRING)))).typecheck(env()));
        rejects(new OpenRFileStmt(INT));
        rejects(new CloseRFileStmt(BOOL));
        rejects(new ReadFileStmt(STRING, "missing"));
        rejects(new CompStmt(new VarDeclStmt("n", new BoolType()), new ReadFileStmt(STRING, "n")));
        rejects(new CompStmt(new VarDeclStmt("n", new IntType()), new ReadFileStmt(INT, "n")));
    }
}