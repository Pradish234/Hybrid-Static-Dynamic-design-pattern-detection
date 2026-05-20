package interpreterpatterns3;

import java.util.HashMap;
import java.util.Map;

interface IntExpression {
    int interpret(Map<String, Integer> context);
}

interface ConditionExpression {
    boolean interpret(Map<String, Integer> context);
}

class IntNumber implements IntExpression {
    private final int value;

    public IntNumber(int value) {
        this.value = value;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return value;
    }
}

class IntVariable implements IntExpression {
    private final String name;

    public IntVariable(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        Integer v = context.get(name);
        return v != null ? v : 0;
    }
}

class GreaterThan implements ConditionExpression {
    private final IntExpression left;
    private final IntExpression right;

    public GreaterThan(IntExpression left, IntExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) > right.interpret(context);
    }
}

class LessThan implements ConditionExpression {
    private final IntExpression left;
    private final IntExpression right;

    public LessThan(IntExpression left, IntExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) < right.interpret(context);
    }
}

public class InterpreterDemo3 {
    public static void main(String[] args) {
        Map<String, Integer> context = new HashMap<>();
        context.put("age", 20);

        ConditionExpression isAdult =
                new GreaterThan(new IntVariable("age"), new IntNumber(17));
        ConditionExpression isChild =
                new LessThan(new IntVariable("age"), new IntNumber(13));

        System.out.println("Is adult? " + isAdult.interpret(context));
        System.out.println("Is child? " + isChild.interpret(context));
    }
}
