package SortingStrategyDemo7;

interface DiscountStrategy {
    double applyDiscount(double amount);
}

class PercentageDiscountStrategy implements DiscountStrategy {
    @Override
    public double applyDiscount(double amount) {
        return amount * 0.9; // 10% off
    }
}

class FlatDiscountStrategy implements DiscountStrategy {
    @Override
    public double applyDiscount(double amount) {
        return amount - 100; // flat 100 off
    }
}

class BillingContext {
    private DiscountStrategy strategy;

    public BillingContext(DiscountStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(DiscountStrategy strategy) {
        this.strategy = strategy;
    }

    public void printBill(double amount) {
        double finalAmt = strategy.applyDiscount(amount);
        System.out.println("Original: " + amount + ", After discount: " + finalAmt);
    }
}

public class SortingStrategyDemo7 {
    public static void main(String[] args) {
        BillingContext context = new BillingContext(new PercentageDiscountStrategy());
        context.printBill(1000);

        context.setStrategy(new FlatDiscountStrategy());
        context.printBill(1000);
    }
}
