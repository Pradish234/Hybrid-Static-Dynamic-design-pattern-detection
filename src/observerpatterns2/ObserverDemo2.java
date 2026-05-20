package observerpatterns2;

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
        System.out.println("Weather update: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class MobileAppObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[MobileApp] Weather: " + message);
    }
}

class DisplayBoardObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[DisplayBoard] Weather: " + message);
    }
}

public class ObserverDemo2 {

    public static void main(String[] args) {
        ConcreteSubject weatherStation = new ConcreteSubject();
        IObserver app = new MobileAppObserver();
        IObserver board = new DisplayBoardObserver();

        weatherStation.registerObserver(app);
        weatherStation.registerObserver(board);

        weatherStation.notifyObservers("Temp 30°C, Sunny");
        weatherStation.notifyObservers("Temp 26°C, Cloudy");

        weatherStation.removeObserver(board);
        weatherStation.notifyObservers("Temp 24°C, Rainy");
    }
}
