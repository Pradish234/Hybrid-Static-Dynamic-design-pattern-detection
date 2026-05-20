package interpreterpatterns1;

import java.util.HashMap;
import java.util.Map;

interface Expression {
    int interpret(Map<String, Integer> context);
}

class NumberExpression implements Expression {
    private final int number;

    public NumberExpression(int number) {
        this.number = number;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return number;
    }
}

class VariableExpression implements Expression {
    private final String name;

    public VariableExpression(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        Integer value = context.get(name);
        return value != null ? value : 0;
    }
}

class AddExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public AddExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) + right.interpret(context);
    }
}

class SubtractExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public SubtractExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) - right.interpret(context);
    }
}

public class InterpreterDemo1 {
    public static void main(String[] args) {
        Map<String, Integer> context = new HashMap<>();
        context.put("x", 10);
        context.put("y", 5);

        Expression expr1 = new AddExpression(new VariableExpression("x"),
                                             new NumberExpression(5));
        Expression expr2 = new SubtractExpression(new VariableExpression("x"),
                                                  new VariableExpression("y"));

        System.out.println("x + 5 = " + expr1.interpret(context));
        System.out.println("x - y = " + expr2.interpret(context));
    }
}
