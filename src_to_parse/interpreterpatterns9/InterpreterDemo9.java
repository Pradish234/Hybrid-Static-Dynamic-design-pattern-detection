package interpreterpatterns9;

import java.util.HashMap;
import java.util.Map;

interface TempExpr {
    double interpret(Map<String, Double> context);
}

interface TempCond {
    boolean interpret(Map<String, Double> context);
}

class CelsiusVar implements TempExpr {
    private final String name;

    public CelsiusVar(String name) {
        this.name = name;
    }

    @Override
    public double interpret(Map<String, Double> context) {
        Double v = context.get(name);
        return v != null ? v : 0.0;
    }
}

class CelsiusConstant implements TempExpr {
    private final double value;

    public CelsiusConstant(double value) {
        this.value = value;
    }

    @Override
    public double interpret(Map<String, Double> context) {
        return value;
    }
}

class GreaterThanCond implements TempCond {
    private final TempExpr left;
    private final TempExpr right;

    public GreaterThanCond(TempExpr left, TempExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Double> context) {
        return left.interpret(context) > right.interpret(context);
    }
}

public class InterpreterDemo9 {
    public static void main(String[] args) {
        Map<String, Double> context = new HashMap<>();
        context.put("tempC", 32.0);

        TempCond isHot = new GreaterThanCond(
                new CelsiusVar("tempC"),
                new CelsiusConstant(30.0)
        );

        System.out.println("Is hot? " + isHot.interpret(context));
    }
}
