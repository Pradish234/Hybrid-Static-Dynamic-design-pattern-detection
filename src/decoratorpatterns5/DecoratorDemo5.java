package decoratorpatterns5;

interface Logger {
    void log(String message);
}

class ConsoleLogger implements Logger {
    public void log(String message) {
        System.out.println(message);
    }
}

abstract class LoggerDecorator implements Logger {
    protected final Logger logger;

    protected LoggerDecorator(Logger logger) {
        this.logger = logger;
    }

    public void log(String message) {
        logger.log(message);
    }
}

class TimestampLogger extends LoggerDecorator {
    public TimestampLogger(Logger logger) {
        super(logger);
    }

    public void log(String message) {
        String ts = "[TS]" + message;
        super.log(ts);
    }
}

class LevelLogger extends LoggerDecorator {
    public LevelLogger(Logger logger) {
        super(logger);
    }

    public void log(String message) {
        super.log("[INFO] " + message);
    }
}

public class DecoratorDemo5 {
    public static void main(String[] args) {
        Logger logger = new ConsoleLogger();
        logger = new TimestampLogger(logger);
        logger = new LevelLogger(logger);

        logger.log("System started");
    }
}
