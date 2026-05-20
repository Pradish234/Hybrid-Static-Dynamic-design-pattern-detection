package interpreterpatterns;

import java.util.HashMap;
import java.util.Map;

public class InterpreterDemo {

    public static void main(String[] args) {

        // context: variable values
        Map<String, Integer> context = new HashMap<>();
        context.put("x", 10);
        context.put("y", 4);

        // Expression: x + 5
        Expression expr1 = new AddExpression(
                new VariableExpression("x"),
                new NumberExpression(5)
        );

        // Expression: x + y - 3  =>  (x + y) - 3
        Expression expr2 = new SubtractExpression(
                new AddExpression(
                        new VariableExpression("x"),
                        new VariableExpression("y")
                ),
                new NumberExpression(3)
        );

        // Evaluate both expressions
        System.out.println("Context: x = 10, y = 4");
        System.out.println("Expression 1: x + 5");
        int result1 = expr1.interpret(context);
        System.out.println("Result 1 = " + result1);

        System.out.println("\nExpression 2: x + y - 3");
        int result2 = expr2.interpret(context);
        System.out.println("Result 2 = " + result2);
    }
}
