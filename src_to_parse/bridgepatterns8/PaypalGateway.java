package bridgepatterns8;

public class PaypalGateway implements PaymentGateway {
    @Override
    public void process(double amount) {
        System.out.println("PayPal processed " + amount);
    }
}