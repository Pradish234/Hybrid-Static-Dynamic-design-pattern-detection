package singletonpatterns;

public class SingletonDemo {

    public static void main(String[] args) {

        System.out.println("=== First access to LoggerSingleton ===");
        LoggerSingleton logger1 = LoggerSingleton.getInstance();
        logger1.log("First message.");

        System.out.println("\n=== Second access to LoggerSingleton ===");
        LoggerSingleton logger2 = LoggerSingleton.getInstance();
        logger2.log("Second message.");

        System.out.println("\nSame instance? " + (logger1 == logger2));
    }
}
