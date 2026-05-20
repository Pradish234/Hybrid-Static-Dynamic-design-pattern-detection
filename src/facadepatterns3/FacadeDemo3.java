package facadepatterns3;

class AccountService {
    public boolean validateAccount(String accNo) {
        System.out.println("AccountService: validating " + accNo);
        return true;
    }
}

class LedgerService {
    public void credit(String accNo, double amount) {
        System.out.println("LedgerService: credit " + amount + " to " + accNo);
    }

    public void debit(String accNo, double amount) {
        System.out.println("LedgerService: debit " + amount + " from " + accNo);
    }
}

class NotificationService {
    public void sendNotification(String accNo, String message) {
        System.out.println("NotificationService: [" + accNo + "] " + message);
    }
}

class BankFacade {
    private final AccountService accountService;
    private final LedgerService ledgerService;
    private final NotificationService notificationService;

    public BankFacade(AccountService accountService,
                      LedgerService ledgerService,
                      NotificationService notificationService) {
        this.accountService = accountService;
        this.ledgerService = ledgerService;
        this.notificationService = notificationService;
    }

    public void deposit(String accNo, double amount) {
        System.out.println("=== Deposit ===");
        if (accountService.validateAccount(accNo)) {
            ledgerService.credit(accNo, amount);
            notificationService.sendNotification(accNo,
                    "Deposit successful: " + amount);
        }
    }

    public void withdraw(String accNo, double amount) {
        System.out.println("=== Withdraw ===");
        if (accountService.validateAccount(accNo)) {
            ledgerService.debit(accNo, amount);
            notificationService.sendNotification(accNo,
                    "Withdrawal successful: " + amount);
        }
    }
}

public class FacadeDemo3 {
    public static void main(String[] args) {
        AccountService accService = new AccountService();
        LedgerService ledgerService = new LedgerService();
        NotificationService notifService = new NotificationService();

        BankFacade bankFacade = new BankFacade(accService, ledgerService, notifService);
        bankFacade.deposit("ACC123", 1000.0);
        bankFacade.withdraw("ACC123", 200.0);
    }
}
