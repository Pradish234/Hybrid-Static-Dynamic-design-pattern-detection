package SortingStrategyDemo3;

interface PaymentStrategy {
    void pay(int amount);
}

class CardPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(int amount) {
        System.out.println("Paying " + amount + " using Credit Card.");
    }
}

class UpiPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(int amount) {
        System.out.println("Paying " + amount + " using UPI.");
    }
}

class CheckoutContext {
    private PaymentStrategy strategy;

    public CheckoutContext(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PaymentStrategy strategy) {
        this.strategy = strategy;
    }

    public void checkout(int amount) {
        strategy.pay(amount);
    }
}

public class SortingStrategyDemo3 {
    public static void main(String[] args) {
        CheckoutContext context = new CheckoutContext(new CardPaymentStrategy());
        context.checkout(1000);

        context.setStrategy(new UpiPaymentStrategy());
        context.checkout(500);
    }
}
