package bridgepatterns8;

public class PaymentDemo {
    public static void main(String[] args) {
        Payment stripe = new OnlinePayment(new StripeGateway());
        stripe.make(120.0);

        Payment paypal = new OnlinePayment(new PaypalGateway());
        paypal.make(250.5);
    }
}