package facadepatterns8;

class FileLogger {
    public void logToFile(String message) {
        System.out.println("FileLogger: " + message);
    }
}

class ConsoleLogger {
    public void logToConsole(String message) {
        System.out.println("ConsoleLogger: " + message);
    }
}

class RemoteLogger {
    public void logToRemote(String message) {
        System.out.println("RemoteLogger: " + message);
    }
}

class LoggingFacade {
    private final FileLogger fileLogger;
    private final ConsoleLogger consoleLogger;
    private final RemoteLogger remoteLogger;

    public LoggingFacade(FileLogger fileLogger,
                         ConsoleLogger consoleLogger,
                         RemoteLogger remoteLogger) {
        this.fileLogger = fileLogger;
        this.consoleLogger = consoleLogger;
        this.remoteLogger = remoteLogger;
    }

    public void logError(String message) {
        System.out.println("=== Logging ERROR ===");
        consoleLogger.logToConsole("ERROR: " + message);
        fileLogger.logToFile("ERROR: " + message);
        remoteLogger.logToRemote("ERROR: " + message);
    }
}

public class FacadeDemo8 {
    public static void main(String[] args) {
        FileLogger fl = new FileLogger();
        ConsoleLogger cl = new ConsoleLogger();
        RemoteLogger rl = new RemoteLogger();

        LoggingFacade logger = new LoggingFacade(fl, cl, rl);
        logger.logError("Database connection failed");
    }
}
