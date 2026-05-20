package commandpatterns9;

interface Command {
    void execute();
}

class Notifier {
    public void sendEmail(String msg) {
        System.out.println("Email: " + msg);
    }

    public void sendSms(String msg) {
        System.out.println("SMS: " + msg);
    }
}

class EmailCommand implements Command {
    private final Notifier notifier;
    private final String message;

    EmailCommand(Notifier notifier, String message) {
        this.notifier = notifier;
        this.message = message;
    }

    public void execute() {
        notifier.sendEmail(message);
    }
}

class SmsCommand implements Command {
    private final Notifier notifier;
    private final String message;

    SmsCommand(Notifier notifier, String message) {
        this.notifier = notifier;
        this.message = message;
    }

    public void execute() {
        notifier.sendSms(message);
    }
}

class NotificationInvoker {
    public void trigger(Command command) {
        command.execute();
    }
}

public class CommandDemo9 {
    public static void main(String[] args) {
        Notifier notifier = new Notifier();
        NotificationInvoker invoker = new NotificationInvoker();

        invoker.trigger(new EmailCommand(notifier, "Welcome!"));
        invoker.trigger(new SmsCommand(notifier, "Your OTP is 1234"));
    }
}
