package decoratorpatterns;

public class DecoratorDemo {

    public static void main(String[] args) {

        // Base notifier
        INotifier notifier = new BasicNotifier();

        // Add email decoration
        notifier = new EmailNotifierDecorator(notifier, "user@example.com");

        // Add SMS decoration on top of that
        notifier = new SmsNotifierDecorator(notifier, "+91-9876543210");

        System.out.println("=== Sending decorated notification ===");
        notifier.send("Your order #5678 has been confirmed.");
    }
}
