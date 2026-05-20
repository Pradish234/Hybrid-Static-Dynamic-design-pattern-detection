package singletonpatterns1;

class LoggerSingleton {

    private static final LoggerSingleton INSTANCE = new LoggerSingleton();

    private LoggerSingleton() {
        System.out.println("LoggerSingleton: constructor called");
    }

    public static LoggerSingleton getInstance() {
        return INSTANCE;
    }

    public void log(String msg) {
        System.out.println("[LOG] " + msg);
    }
}

public class SingletonDemo1 {

    public static void main(String[] args) {
        LoggerSingleton logger1 = LoggerSingleton.getInstance();
        logger1.log("First message");

        LoggerSingleton logger2 = LoggerSingleton.getInstance();
        logger2.log("Second message");

        System.out.println("Same instance? " + (logger1 == logger2));
    }
}
