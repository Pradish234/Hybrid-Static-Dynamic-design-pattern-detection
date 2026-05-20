package observerpatterns4;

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
            System.out.println("Subscribed: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Unsubscribed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Breaking news: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class WebClientObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[WebClient] News: " + message);
    }
}

class MobileClientObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[MobileClient] News: " + message);
    }
}

public class ObserverDemo4 {

    public static void main(String[] args) {
        ConcreteSubject newsFeed = new ConcreteSubject();
        IObserver web = new WebClientObserver();
        IObserver mobile = new MobileClientObserver();

        newsFeed.registerObserver(web);
        newsFeed.registerObserver(mobile);

        newsFeed.notifyObservers("Observer pattern implemented!");
        newsFeed.notifyObservers("New article published.");

        newsFeed.removeObserver(web);
        newsFeed.notifyObservers("Exclusive: Only mobile subscriber sees this.");
    }
}
