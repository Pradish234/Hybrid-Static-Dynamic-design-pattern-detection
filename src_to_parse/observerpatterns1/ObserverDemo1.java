package observerpatterns1;

import java.util.ArrayList;
import java.util.List;

interface IObserver {
    void update(String message);
}

interface ISubject {
    void registerObserver(IObserver observer);
    void removeObserver(IObserver observer);
    void notifyObservers(String message);
}

class ConcreteSubject implements ISubject {

    private final List<IObserver> observers = new ArrayList<>();

    @Override
    public void registerObserver(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Registered observer: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Removed observer: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Notifying observers: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class EmailObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Email] Received: " + message);
    }
}

class SmsObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[SMS] Received: " + message);
    }
}

public class ObserverDemo1 {

    public static void main(String[] args) {
        ConcreteSubject subject = new ConcreteSubject();
        IObserver email = new EmailObserver();
        IObserver sms = new SmsObserver();

        subject.registerObserver(email);
        subject.registerObserver(sms);

        subject.notifyObservers("Demo1: System started");
        subject.notifyObservers("Demo1: New notification available");

        subject.removeObserver(email);
        subject.notifyObservers("Demo1: Only SMS observer should get this");
    }
}
