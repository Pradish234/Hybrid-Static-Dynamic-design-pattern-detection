package interpreterpatterns5;

import java.util.HashMap;
import java.util.Map;

interface ValueExpression {
    int interpret(Map<String, Integer> context);
}

interface BoolCond {
    boolean interpret(Map<String, Integer> context);
}

class ValNumber implements ValueExpression {
    private final int value;

    public ValNumber(int value) {
        this.value = value;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return value;
    }
}

class ValVariable implements ValueExpression {
    private final String name;

    public ValVariable(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        Integer v = context.get(name);
        return v != null ? v : 0;
    }
}

class EqualsCond implements BoolCond {
    private final ValueExpression left;
    private final ValueExpression right;

    public EqualsCond(ValueExpression left, ValueExpression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) == right.interpret(context);
    }
}

public class InterpreterDemo5 {
    public static void main(String[] args) {
        Map<String, Integer> context = new HashMap<>();
        context.put("pin", 1234);

        BoolCond isCorrectPin =
                new EqualsCond(new ValVariable("pin"), new ValNumber(1234));
        BoolCond isWrongPin =
                new EqualsCond(new ValVariable("pin"), new ValNumber(9999));

        System.out.println("Correct PIN? " + isCorrectPin.interpret(context));
        System.out.println("Wrong PIN? " + isWrongPin.interpret(context));
    }
}
