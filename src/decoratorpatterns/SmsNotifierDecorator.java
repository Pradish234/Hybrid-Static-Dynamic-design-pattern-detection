package decoratorpatterns;

public class SmsNotifierDecorator extends NotifierDecorator {

    private final String phoneNumber;

    public SmsNotifierDecorator(INotifier wrappedNotifier, String phoneNumber) {
        super(wrappedNotifier);
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void send(String message) {
        super.send(message); // call base chain
        System.out.println("[SMS] Sending SMS to " + phoneNumber + " with message: " + message);
    }
}
