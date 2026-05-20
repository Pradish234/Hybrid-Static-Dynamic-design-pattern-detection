package decoratorpatterns;

public class EmailNotifierDecorator extends NotifierDecorator {

    private final String email;

    public EmailNotifierDecorator(INotifier wrappedNotifier, String email) {
        super(wrappedNotifier);
        this.email = email;
    }

    @Override
    public void send(String message) {
        super.send(message); // call base chain
        System.out.println("[EMAIL] Sending email to " + email + " with message: " + message);
    }
}
