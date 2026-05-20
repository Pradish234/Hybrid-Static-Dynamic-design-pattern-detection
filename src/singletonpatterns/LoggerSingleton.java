package singletonpatterns;

public class LoggerSingleton {

    // single instance (eager initialization)
    private static final LoggerSingleton INSTANCE = new LoggerSingleton();

    // private constructor to prevent external instantiation
    private LoggerSingleton() {
        System.out.println("LoggerSingleton instance created.");
    }

    // global access point
    public static LoggerSingleton getInstance() {
        return INSTANCE;
    }

    // some behavior
    public void log(String message) {
        System.out.println("[LOG] " + message);
    }
}
