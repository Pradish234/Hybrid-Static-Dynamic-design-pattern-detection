package interpreterpatterns8;

import java.util.HashMap;
import java.util.Map;

interface PriceExpr {
    double interpret(Map<String, Double> context);
}

class BasePrice implements PriceExpr {
    private final String name;

    public BasePrice(String name) {
        this.name = name;
    }

    @Override
    public double interpret(Map<String, Double> context) {
        Double v = context.get(name);
        return v != null ? v : 0.0;
    }
}

class PercentageDiscount implements PriceExpr {
    private final PriceExpr expr;
    private final double percent;

    public PercentageDiscount(PriceExpr expr, double percent) {
        this.expr = expr;
        this.percent = percent;
    }

    @Override
    public double interpret(Map<String, Double> context) {
        double base = expr.interpret(context);
        return base - base * (percent / 100.0);
    }
}

public class InterpreterDemo8 {
    public static void main(String[] args) {
        Map<String, Double> context = new HashMap<>();
        context.put("itemPrice", 1000.0);

        PriceExpr tenPercentOff =
                new PercentageDiscount(new BasePrice("itemPrice"), 10.0);

        double finalPrice = tenPercentOff.interpret(context);
        System.out.println("Final price after discount = " + finalPrice);
    }
}
