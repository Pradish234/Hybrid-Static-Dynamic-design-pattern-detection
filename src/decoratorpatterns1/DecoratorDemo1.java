package decoratorpatterns1;

interface Notifier {
    void send(String message);
}

class BasicNotifier implements Notifier {
    public void send(String message) {
        System.out.println("Basic notifier: " + message);
    }
}

abstract class NotifierDecorator implements Notifier {
    protected final Notifier wrappee;

    protected NotifierDecorator(Notifier wrappee) {
        this.wrappee = wrappee;
    }

    public void send(String message) {
        wrappee.send(message);
    }
}

class EmailNotifier extends NotifierDecorator {
    public EmailNotifier(Notifier wrappee) {
        super(wrappee);
    }

    public void send(String message) {
        super.send(message);
        System.out.println("   + Email sent: " + message);
    }
}

class SmsNotifier extends NotifierDecorator {
    public SmsNotifier(Notifier wrappee) {
        super(wrappee);
    }

    public void send(String message) {
        super.send(message);
        System.out.println("   + SMS sent: " + message);
    }
}

public class DecoratorDemo1 {
    public static void main(String[] args) {
        Notifier notifier = new BasicNotifier();
        notifier = new EmailNotifier(notifier);
        notifier = new SmsNotifier(notifier);

        notifier.send("Order shipped!");
    }
}
