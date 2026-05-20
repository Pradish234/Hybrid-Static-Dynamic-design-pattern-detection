package bridgepatterns8;

public class StripeGateway implements PaymentGateway {
    @Override
    public void process(double amount) {
        System.out.println("Stripe processed " + amount);
    }
}