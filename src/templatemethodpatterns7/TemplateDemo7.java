package templatemethodpatterns7;

abstract class PaymentProcess {
    public final void processPayment() {
        validateDetails();
        debitAmount();
        sendReceipt();
    }

    protected abstract void validateDetails();
    protected abstract void debitAmount();

    protected void sendReceipt() {
        System.out.println("Sending payment receipt to user.");
    }
}

class CreditCardPayment extends PaymentProcess {
    @Override
    protected void validateDetails() {
        System.out.println("Validating credit card details.");
    }

    @Override
    protected void debitAmount() {
        System.out.println("Debiting amount from credit card.");
    }
}

class UpiPayment extends PaymentProcess {
    @Override
    protected void validateDetails() {
        System.out.println("Validating UPI ID and PIN.");
    }

    @Override
    protected void debitAmount() {
        System.out.println("Debiting amount through UPI.");
    }
}

public class TemplateDemo7 {
    public static void main(String[] args) {
        PaymentProcess card = new CreditCardPayment();
        card.processPayment();

        PaymentProcess upi = new UpiPayment();
        upi.processPayment();
    }
}
