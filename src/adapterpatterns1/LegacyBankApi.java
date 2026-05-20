package adapterpatterns1;

public class LegacyBankApi {
    public void makeTransfer(double value) {
        System.out.println("Legacy bank transfer of " + value);
    }
}