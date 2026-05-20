package SortingStrategyDemo2;

interface TextFormatStrategy {
    String format(String input);
}

class UpperCaseStrategy implements TextFormatStrategy {
    @Override
    public String format(String input) {
        return input.toUpperCase();
    }
}

class LowerCaseStrategy implements TextFormatStrategy {
    @Override
    public String format(String input) {
        return input.toLowerCase();
    }
}

class TextFormatterContext {
    private TextFormatStrategy strategy;

    public TextFormatterContext(TextFormatStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(TextFormatStrategy strategy) {
        this.strategy = strategy;
    }

    public void print(String input) {
        System.out.println(strategy.format(input));
    }
}

public class SortingStrategyDemo2 {
    public static void main(String[] args) {
        TextFormatterContext context = new TextFormatterContext(new UpperCaseStrategy());
        context.print("Hello Strategy Pattern");

        context.setStrategy(new LowerCaseStrategy());
        context.print("Hello Strategy Pattern");
    }
}
