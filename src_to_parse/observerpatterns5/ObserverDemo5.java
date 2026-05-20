package observerpatterns5;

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
            System.out.println("User joined: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("User left: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Chat message: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class DesktopClientObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Desktop] Chat: " + message);
    }
}

class TabletClientObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Tablet] Chat: " + message);
    }
}

public class ObserverDemo5 {

    public static void main(String[] args) {
        ConcreteSubject chatRoom = new ConcreteSubject();
        IObserver desktop = new DesktopClientObserver();
        IObserver tablet = new TabletClientObserver();

        chatRoom.registerObserver(desktop);
        chatRoom.registerObserver(tablet);

        chatRoom.notifyObservers("User A: Hi everyone!");
        chatRoom.notifyObservers("User B: Hello!");

        chatRoom.removeObserver(tablet);
        chatRoom.notifyObservers("User C: Only desktop sees this.");
    }
}
