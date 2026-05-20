package observerpatterns9;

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
            System.out.println("Monitor added: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Monitor removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Grid alert: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class ControlRoomObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[ControlRoom] Handling: " + message);
    }
}

class DashboardObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Dashboard] Displaying: " + message);
    }
}

public class ObserverDemo9 {

    public static void main(String[] args) {
        ConcreteSubject grid = new ConcreteSubject();
        IObserver controlRoom = new ControlRoomObserver();
        IObserver dashboard = new DashboardObserver();

        grid.registerObserver(controlRoom);
        grid.registerObserver(dashboard);

        grid.notifyObservers("Voltage spike detected.");
        grid.notifyObservers("Substation offline.");

        grid.removeObserver(dashboard);
        grid.notifyObservers("Backup generator activated.");
    }
}
