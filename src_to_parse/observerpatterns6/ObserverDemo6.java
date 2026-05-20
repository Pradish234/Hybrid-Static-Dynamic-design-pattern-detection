package observerpatterns6;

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
            System.out.println("Listener added: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Listener removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Download status: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class ProgressBarObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[ProgressBar] " + message);
    }
}

class ConsoleLogObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[ConsoleLog] " + message);
    }
}

public class ObserverDemo6 {

    public static void main(String[] args) {
        ConcreteSubject download = new ConcreteSubject();
        IObserver bar = new ProgressBarObserver();
        IObserver console = new ConsoleLogObserver();

        download.registerObserver(bar);
        download.registerObserver(console);

        download.notifyObservers("Started (0%)");
        download.notifyObservers("Halfway (50%)");
        download.notifyObservers("Completed (100%)");

        download.removeObserver(bar);
        download.notifyObservers("Post-processing");
    }
}
