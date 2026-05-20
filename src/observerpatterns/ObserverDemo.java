package observerpatterns;

public class ObserverDemo {

    public static void main(String[] args) {

        ConcreteSubject subject = new ConcreteSubject();

        IObserver emailObs = new EmailObserver("user@example.com");
        IObserver smsObs   = new SmsObserver("+91-9876543210");

        subject.registerObserver(emailObs);
        subject.registerObserver(smsObs);

        System.out.println("=== First update ===");
        subject.notifyObservers("Order #1234 has been shipped.");

        // Remove one observer
        subject.removeObserver(emailObs);

        System.out.println("\n=== Second update (only SMS) ===");
        subject.notifyObservers("Order #1234 has been delivered.");
    }
}
