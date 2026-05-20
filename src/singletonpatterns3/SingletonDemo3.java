package singletonpatterns3;

class SyncLogger {

    private static SyncLogger instance;

    private SyncLogger() {
        System.out.println("SyncLogger: constructor called");
    }

    public static synchronized SyncLogger getInstance() {
        if (instance == null) {
            instance = new SyncLogger();
        }
        return instance;
    }

    public void log(String msg) {
        System.out.println("[SyncLOG] " + msg);
    }
}

public class SingletonDemo3 {

    public static void main(String[] args) {
        SyncLogger s1 = SyncLogger.getInstance();
        s1.log("Message 1");

        SyncLogger s2 = SyncLogger.getInstance();
        s2.log("Message 2");

        System.out.println("Same instance? " + (s1 == s2));
    }
}
