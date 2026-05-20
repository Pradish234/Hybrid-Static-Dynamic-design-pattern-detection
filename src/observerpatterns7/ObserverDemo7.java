package observerpatterns7;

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
            System.out.println("Sensor registered: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Sensor removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Alarm event: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class SirenObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Siren] Triggered: " + message);
    }
}

class LightObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[WarningLight] Flashing for: " + message);
    }
}

public class ObserverDemo7 {

    public static void main(String[] args) {
        ConcreteSubject alarmSystem = new ConcreteSubject();
        IObserver siren = new SirenObserver();
        IObserver light = new LightObserver();

        alarmSystem.registerObserver(siren);
        alarmSystem.registerObserver(light);

        alarmSystem.notifyObservers("Door opened");
        alarmSystem.notifyObservers("Window broken");

        alarmSystem.removeObserver(siren);
        alarmSystem.notifyObservers("Motion detected in hallway");
    }
}
