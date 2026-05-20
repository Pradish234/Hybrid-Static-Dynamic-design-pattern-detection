package singletonpatterns2;

class LazyLogger {

    private static LazyLogger instance;

    private LazyLogger() {
        System.out.println("LazyLogger: constructor called");
    }

    public static LazyLogger getInstance() {
        if (instance == null) {
            instance = new LazyLogger();
        }
        return instance;
    }

    public void log(String msg) {
        System.out.println("[LazyLOG] " + msg);
    }
}

public class SingletonDemo2 {

    public static void main(String[] args) {
        LazyLogger l1 = LazyLogger.getInstance();
        l1.log("First");

        LazyLogger l2 = LazyLogger.getInstance();
        l2.log("Second");

        System.out.println("Same instance? " + (l1 == l2));
    }
}
