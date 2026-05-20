package commandpatterns5;

interface Command {
    void execute();
}

class BankAccount {
    private int balance = 0;

    public void deposit(int amount) {
        balance += amount;
        System.out.println("Deposited " + amount + ", balance=" + balance);
    }

    public void withdraw(int amount) {
        balance -= amount;
        System.out.println("Withdrew " + amount + ", balance=" + balance);
    }
}

class DepositCommand implements Command {
    private final BankAccount account;
    private final int amount;

    DepositCommand(BankAccount account, int amount) {
        this.account = account;
        this.amount = amount;
    }

    public void execute() {
        account.deposit(amount);
    }
}

class WithdrawCommand implements Command {
    private final BankAccount account;
    private final int amount;

    WithdrawCommand(BankAccount account, int amount) {
        this.account = account;
        this.amount = amount;
    }

    public void execute() {
        account.withdraw(amount);
    }
}

class TransactionInvoker {
    public void submit(Command command) {
        command.execute();
    }
}

public class CommandDemo5 {
    public static void main(String[] args) {
        BankAccount account = new BankAccount();
        TransactionInvoker invoker = new TransactionInvoker();

        invoker.submit(new DepositCommand(account, 100));
        invoker.submit(new WithdrawCommand(account, 40));
        invoker.submit(new DepositCommand(account, 60));
    }
}
