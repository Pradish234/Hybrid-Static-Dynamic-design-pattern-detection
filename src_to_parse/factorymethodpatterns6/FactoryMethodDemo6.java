package factorymethodpatterns6;

interface Logger {
    void log(String message);
}

class FileLogger implements Logger {
    @Override
    public void log(String message) {
        System.out.println("FileLogger: " + message);
    }
}

class ConsoleLogger implements Logger {
    @Override
    public void log(String message) {
        System.out.println("ConsoleLogger: " + message);
    }
}

abstract class LoggerCreator {
    public abstract Logger createLogger();

    public void logError(String message) {
        Logger logger = createLogger();
        logger.log("ERROR: " + message);
    }
}

class FileLoggerCreator extends LoggerCreator {
    @Override
    public Logger createLogger() {
        Logger l = new FileLogger();
        l.log("Logger created");
        return l;
    }
}

class ConsoleLoggerCreator extends LoggerCreator {
    @Override
    public Logger createLogger() {
        Logger l = new ConsoleLogger();
        l.log("Logger created");
        return l;
    }
}

public class FactoryMethodDemo6 {
    public static void main(String[] args) {
        LoggerCreator fileCreator = new FileLoggerCreator();
        LoggerCreator consoleCreator = new ConsoleLoggerCreator();

        fileCreator.logError("File not found");
        consoleCreator.logError("Null pointer");
    }
}
