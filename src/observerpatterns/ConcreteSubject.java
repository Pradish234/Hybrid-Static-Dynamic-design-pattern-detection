package observerpatterns;

import java.util.ArrayList;
import java.util.List;

public class ConcreteSubject implements ISubject {

    private final List<IObserver> observers = new ArrayList<>();
    private String latestMessage;

    @Override
    public void registerObserver(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        this.latestMessage = message;
        for (IObserver observer : observers) {
            observer.update(latestMessage);
        }
    }
}
