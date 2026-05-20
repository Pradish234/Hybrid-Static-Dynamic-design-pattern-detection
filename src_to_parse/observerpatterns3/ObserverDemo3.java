package observerpatterns3;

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
            System.out.println("Registered: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Stock update: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class TraderObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Trader] Reacting to: " + message);
    }
}

class LoggerObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Logger] Logged change: " + message);
    }
}

public class ObserverDemo3 {

    public static void main(String[] args) {
        ConcreteSubject stockFeed = new ConcreteSubject();
        IObserver trader = new TraderObserver();
        IObserver logger = new LoggerObserver();

        stockFeed.registerObserver(trader);
        stockFeed.registerObserver(logger);

        stockFeed.notifyObservers("AAPL up 2%");
        stockFeed.notifyObservers("TSLA down 1%");

        stockFeed.removeObserver(trader);
        stockFeed.notifyObservers("GOOG up 3%");
    }
}
