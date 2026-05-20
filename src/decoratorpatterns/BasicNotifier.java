package decoratorpatterns;

public class BasicNotifier implements INotifier {

    @Override
    public void send(String message) {
        System.out.println("[BASIC] Sending base notification: " + message);
    }
}
