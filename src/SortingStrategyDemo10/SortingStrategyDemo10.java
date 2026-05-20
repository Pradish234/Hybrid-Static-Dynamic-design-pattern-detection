package SortingStrategyDemo10;

interface TaxStrategy {
    double calculate(double income);
}

class NormalTaxStrategy implements TaxStrategy {
    @Override
    public double calculate(double income) {
        return income * 0.20; // 20%
    }
}

class ReducedTaxStrategy implements TaxStrategy {
    @Override
    public double calculate(double income) {
        return income * 0.10; // 10%
    }
}

class TaxCalculatorContext {
    private TaxStrategy strategy;

    public TaxCalculatorContext(TaxStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(TaxStrategy strategy) {
        this.strategy = strategy;
    }

    public void printTax(double income) {
        double tax = strategy.calculate(income);
        System.out.println("Income: " + income + ", Tax: " + tax);
    }
}

public class SortingStrategyDemo10 {
    public static void main(String[] args) {
        TaxCalculatorContext context = new TaxCalculatorContext(new NormalTaxStrategy());
        context.printTax(500000);

        context.setStrategy(new ReducedTaxStrategy());
        context.printTax(500000);
    }
}
