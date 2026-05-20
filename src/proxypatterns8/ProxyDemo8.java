package proxypatterns8;

interface Payment {
    void pay();
}

class RealPayment implements Payment {

    @Override
    public void pay() {
        System.out.println("Processing real payment...");
    }
}

class PaymentProxy implements Payment {

    private RealPayment realPayment = new RealPayment();
    private boolean authenticated;

    public PaymentProxy(boolean authenticated) {
        this.authenticated = authenticated;
    }

    @Override
    public void pay() {
        System.out.println("PaymentProxy: verifying authentication");

        if (authenticated) {
            realPayment.pay();
        } else {
            System.out.println("Payment failed: user not authenticated");
        }
    }
}

public class ProxyDemo8 {

    public static void main(String[] args) {
        Payment p = new PaymentProxy(false);
        p.pay();

        Payment p2 = new PaymentProxy(true);
        p2.pay();
    }
}
