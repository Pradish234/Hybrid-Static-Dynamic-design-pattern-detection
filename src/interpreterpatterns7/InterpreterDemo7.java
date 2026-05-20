package interpreterpatterns7;

import java.util.HashMap;
import java.util.Map;

interface StringExpr {
    int interpret(Map<String, String> context);
}

class LiteralString implements StringExpr {
    private final String value;

    public LiteralString(String value) {
        this.value = value;
    }

    @Override
    public int interpret(Map<String, String> context) {
        return value.length();
    }
}

class StringVar implements StringExpr {
    private final String name;

    public StringVar(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, String> context) {
        String v = context.get(name);
        return v != null ? v.length() : 0;
    }
}

class AddLengthExpr implements StringExpr {
    private final StringExpr left;
    private final StringExpr right;

    public AddLengthExpr(StringExpr left, StringExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, String> context) {
        return left.interpret(context) + right.interpret(context);
    }
}

public class InterpreterDemo7 {
    public static void main(String[] args) {
        Map<String, String> context = new HashMap<>();
        context.put("firstName", "Pradish");
        context.put("lastName", "V");

        StringExpr expr = new AddLengthExpr(
                new StringVar("firstName"),
                new LiteralString("AI")
        );

        int length = expr.interpret(context);
        System.out.println("Computed length = " + length);
    }
}
