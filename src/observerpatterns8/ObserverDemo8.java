package observerpatterns8;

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
            System.out.println("Student subscribed: " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void removeObserver(IObserver observer) {
        observers.remove(observer);
        System.out.println("Student unsubscribed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers(String message) {
        System.out.println("Course update: \"" + message + "\"");
        for (IObserver observer : observers) {
            observer.update(message);
        }
    }
}

class EmailStudentObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[EmailStudent] " + message);
    }
}

class AppStudentObserver implements IObserver {
    @Override
    public void update(String message) {
        System.out.println("[AppStudent] " + message);
    }
}

public class ObserverDemo8 {

    public static void main(String[] args) {
        ConcreteSubject course = new ConcreteSubject();
        IObserver emailStudent = new EmailStudentObserver();
        IObserver appStudent = new AppStudentObserver();

        course.registerObserver(emailStudent);
        course.registerObserver(appStudent);

        course.notifyObservers("New lecture uploaded.");
        course.notifyObservers("Assignment deadline extended.");

        course.removeObserver(appStudent);
        course.notifyObservers("Live Q&A session tomorrow.");
    }
}
