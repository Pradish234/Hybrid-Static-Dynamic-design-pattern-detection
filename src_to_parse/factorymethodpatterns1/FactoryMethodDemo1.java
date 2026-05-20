package factorymethodpatterns1;

interface Notification {
    void send();
}

class EmailNotification implements Notification {
    private final String message;

    public EmailNotification(String message) {
        this.message = message;
    }

    @Override
    public void send() {
        System.out.println("EmailNotification: sending email -> " + message);
    }
}

class SmsNotification implements Notification {
    private final String message;

    public SmsNotification(String message) {
        this.message = message;
    }

    @Override
    public void send() {
        System.out.println("SmsNotification: sending SMS -> " + message);
    }
}

abstract class NotificationCreator {
    public abstract Notification createNotification(String msg);

    // template-like: factory method + extra behavior
    public void notifyUser(String msg) {
        Notification n = createNotification(msg);  // factory call → creation
        n.send();                                  // invocation on product
    }
}

class EmailNotificationCreator extends NotificationCreator {
    @Override
    public Notification createNotification(String msg) {
        Notification n = new EmailNotification(msg);
        n.send();  // extra call to satisfy y.n → ∧z.q relation, if needed
        return n;
    }
}

class SmsNotificationCreator extends NotificationCreator {
    @Override
    public Notification createNotification(String msg) {
        Notification n = new SmsNotification(msg);
        n.send();
        return n;
    }
}

public class FactoryMethodDemo1 {
    public static void main(String[] args) {
        NotificationCreator creator = new EmailNotificationCreator();
        Notification n1 = creator.createNotification("Welcome via Email");

        creator = new SmsNotificationCreator();
        Notification n2 = creator.createNotification("Welcome via SMS");

        n1.send();
        n2.send();
    }
}
