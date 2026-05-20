package observerpatterns10;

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
            System.out.println("Team member added: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Team member removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Task update: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class DeveloperObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Developer] Notified: " + message);
    }
}

class TesterObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[Tester] Notified: " + message);
    }
}

public class ObserverDemo10 {

    public static void main(String[] args) {
        ConcreteSubject taskBoard = new ConcreteSubject();
        IObserver dev = new DeveloperObserver();
        IObserver tester = new TesterObserver();

        taskBoard.registerObserver(dev);
        taskBoard.registerObserver(tester);

        taskBoard.notifyObservers("Task #101 moved to In Progress.");
        taskBoard.notifyObservers("Task #101 moved to In Review.");

        taskBoard.removeObserver(dev);
        taskBoard.notifyObservers("Task #101 moved to Done.");
    }
}
