package observerpatterns;

public class EmailObserver implements IObserver {

    private final String userEmail;

    public EmailObserver(String userEmail) {
        this.userEmail = userEmail;
    }

    @Override
    public void update(String message) {
        System.out.println("[EMAIL to " + userEmail + "] " + message);
    }
}
