package bridgepatterns8;

public abstract class Payment {
    protected PaymentGateway gateway;

    protected Payment(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public abstract void make(double amount);
}