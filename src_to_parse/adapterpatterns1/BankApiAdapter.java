package adapterpatterns1;

public class BankApiAdapter implements PaymentProcessor {

    private final LegacyBankApi bankApi;

    public BankApiAdapter(LegacyBankApi bankApi) {
        this.bankApi = bankApi;
    }

    @Override
    public void pay(double amount) {
        bankApi.makeTransfer(amount);
    }
}