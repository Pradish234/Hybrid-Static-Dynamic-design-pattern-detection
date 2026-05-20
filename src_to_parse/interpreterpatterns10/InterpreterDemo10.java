package interpreterpatterns10;

import java.util.HashMap;
import java.util.Map;

interface ScoreExpr {
    int interpret(Map<String, Integer> context);
}

interface ScoreCond {
    boolean interpret(Map<String, Integer> context);
}

class ScoreVar implements ScoreExpr {
    private final String name;

    public ScoreVar(String name) {
        this.name = name;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        Integer v = context.get(name);
        return v != null ? v : 0;
    }
}

class ScoreConst implements ScoreExpr {
    private final int value;

    public ScoreConst(int value) {
        this.value = value;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return value;
    }
}

class ScoreAdd implements ScoreExpr {
    private final ScoreExpr left;
    private final ScoreExpr right;

    public ScoreAdd(ScoreExpr left, ScoreExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Map<String, Integer> context) {
        return left.interpret(context) + right.interpret(context);
    }
}

class ScoreGreaterThan implements ScoreCond {
    private final ScoreExpr left;
    private final ScoreExpr right;

    public ScoreGreaterThan(ScoreExpr left, ScoreExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean interpret(Map<String, Integer> context) {
        return left.interpret(context) > right.interpret(context);
    }
}

public class InterpreterDemo10 {
    public static void main(String[] args) {
        Map<String, Integer> context = new HashMap<>();
        context.put("assignment", 30);
        context.put("exam", 60);

        ScoreExpr totalScore =
                new ScoreAdd(new ScoreVar("assignment"), new ScoreVar("exam"));
        ScoreCond passCond =
                new ScoreGreaterThan(totalScore, new ScoreConst(50));

        System.out.println("Total score = " + totalScore.interpret(context));
        System.out.println("Pass? " + passCond.interpret(context));
    }
}
