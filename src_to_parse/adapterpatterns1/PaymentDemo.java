package adapterpatterns1;

public class PaymentDemo {
    public static void main(String[] args) {
        PaymentProcessor card = new CardPaymentProcessor();
        card.pay(100.0);

        PaymentProcessor bank = new BankApiAdapter(new LegacyBankApi());
        bank.pay(250.0);
    }
}