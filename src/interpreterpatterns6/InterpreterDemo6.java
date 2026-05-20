package interpreterpatterns6;

import java.util.HashMap;
import java.util.Map;

interface LogicExpr {
    boolean interpret(Map<String, Boolean> context);
}

class LogicVar implements LogicExpr {
    private final String name;

    public LogicVar(String name) {
        this.name = name;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        Boolean v = context.get(name);
        return v != null && v;
    }
}

class NotExpr implements LogicExpr {
    private final LogicExpr expr;

    public NotExpr(LogicExpr expr) {
        this.expr = expr;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        return !expr.interpret(context);
    }
}

class OrExpr implements LogicExpr {
    private final LogicExpr left;
    private final LogicExpr right;

    public OrExpr(LogicExpr left, LogicExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        return left.interpret(context) || right.interpret(context);
    }
}

public class InterpreterDemo6 {
    public static void main(String[] args) {
        Map<String, Boolean> context = new HashMap<>();
        context.put("loggedIn", true);
        context.put("hasToken", false);

        // loggedIn OR NOT hasToken
        LogicExpr expr = new OrExpr(new LogicVar("loggedIn"),
                                    new NotExpr(new LogicVar("hasToken")));

        System.out.println("Expression result = " + expr.interpret(context));
    }
}
