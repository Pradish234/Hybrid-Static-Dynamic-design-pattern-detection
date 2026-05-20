package SortingStrategyDemo8;

interface NotificationStrategy {
    void send(String to, String message);
}

class EmailNotificationStrategy implements NotificationStrategy {
    @Override
    public void send(String to, String message) {
        System.out.println("Sending EMAIL to " + to + ": " + message);
    }
}

class SmsNotificationStrategy implements NotificationStrategy {
    @Override
    public void send(String to, String message) {
        System.out.println("Sending SMS to " + to + ": " + message);
    }
}

class NotifierContext {
    private NotificationStrategy strategy;

    public NotifierContext(NotificationStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(NotificationStrategy strategy) {
        this.strategy = strategy;
    }

    public void notifyUser(String to, String message) {
        strategy.send(to, message);
    }
}

public class SortingStrategyDemo8 {
    public static void main(String[] args) {
        NotifierContext context = new NotifierContext(new EmailNotificationStrategy());
        context.notifyUser("user@example.com", "Welcome!");

        context.setStrategy(new SmsNotificationStrategy());
        context.notifyUser("+91-9876543210", "Your OTP is 1234");
    }
}
