package observerpatterns;

public class SmsObserver implements IObserver {

    private final String phoneNumber;

    public SmsObserver(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public void update(String message) {
        System.out.println("[SMS to " + phoneNumber + "] " + message);
    }
}
	