package interpreterpatterns4;

import java.util.HashMap;
import java.util.Map;

interface Expr {
    int interpret(Map<String, Integer> context);
}

class ConstExpr implements Expr {
    private final int value;

    public ConstExpr(int value) {
        this.value = value;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return value;
    }
}

class VarExpr implements Expr {
    private final String name;

    public VarExpr(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        Integer v = context.get(name);
        return v != null ? v : 0;
    }
}

class MultiplyExpr implements Expr {
    private final Expr left;
    private final Expr right;

    public MultiplyExpr(Expr left, Expr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) * right.interpret(context);
    }
}

class AddExpr implements Expr {
    private final Expr left;
    private final Expr right;

    public AddExpr(Expr left, Expr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) + right.interpret(context);
    }
}

public class InterpreterDemo4 {
    public static void main(String[] args) {
        Map<String, Integer> context = new HashMap<>();
        context.put("a", 2);
        context.put("b", 3);

        // (a * 3) + (b * 2)
        Expr expr = new AddExpr(
                new MultiplyExpr(new VarExpr("a"), new ConstExpr(3)),
                new MultiplyExpr(new VarExpr("b"), new ConstExpr(2))
        );

        int result = expr.interpret(context);
        System.out.println("Result = " + result);
    }
}
