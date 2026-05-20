package SortingStrategyDemo6;

interface LogStrategy {
    void log(String message);
}

class ConsoleLogStrategy implements LogStrategy {
    @Override
    public void log(String message) {
        System.out.println("[Console] " + message);
    }
}

class FileLogStrategy implements LogStrategy {
    @Override
    public void log(String message) {
        // Not actually writing to file, just simulating.
        System.out.println("[File] " + message + " (simulated write)");
    }
}

class LoggerContext {
    private LogStrategy strategy;

    public LoggerContext(LogStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(LogStrategy strategy) {
        this.strategy = strategy;
    }

    public void logMessage(String msg) {
        strategy.log(msg);
    }
}

public class SortingStrategyDemo6 {
    public static void main(String[] args) {
        LoggerContext logger = new LoggerContext(new ConsoleLogStrategy());
        logger.logMessage("Application started");

        logger.setStrategy(new FileLogStrategy());
        logger.logMessage("An error occurred");
    }
}
