package interpreterpatterns2;

import java.util.HashMap;
import java.util.Map;

interface BoolExpression {
    boolean interpret(Map<String, Boolean> context);
}

class BoolVariable implements BoolExpression {
    private final String name;

    public BoolVariable(String name) {
        this.name = name;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        Boolean v = context.get(name);
        return v != null && v;
    }
}

class BoolConstant implements BoolExpression {
    private final boolean value;

    public BoolConstant(boolean value) {
        this.value = value;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        return value;
    }
}

class AndExpression implements BoolExpression {
    private final BoolExpression left;
    private final BoolExpression right;

    public AndExpression(BoolExpression left, BoolExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        return left.interpret(context) && right.interpret(context);
    }
}

class OrExpression implements BoolExpression {
    private final BoolExpression left;
    private final BoolExpression right;

    public OrExpression(BoolExpression left, BoolExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Boolean> context) {
        return left.interpret(context) || right.interpret(context);
    }
}

public class InterpreterDemo2 {
    public static void main(String[] args) {
        Map<String, Boolean> context = new HashMap<>();
        context.put("isAdmin", true);
        context.put("isOwner", false);

        BoolExpression rule1 = new OrExpression(new BoolVariable("isAdmin"),
                                                new BoolVariable("isOwner"));
        BoolExpression rule2 = new AndExpression(new BoolVariable("isAdmin"),
                                                 new BoolConstant(true));

        System.out.println("Rule1 result = " + rule1.interpret(context));
        System.out.println("Rule2 result = " + rule2.interpret(context));
    }
}
