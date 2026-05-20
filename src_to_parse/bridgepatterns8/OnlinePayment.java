package bridgepatterns8;

public class OnlinePayment extends Payment {

    public OnlinePayment(PaymentGateway gateway) {
        super(gateway);
    }

    @Override
    public void make(double amount) {
        gateway.process(amount);
    }
}