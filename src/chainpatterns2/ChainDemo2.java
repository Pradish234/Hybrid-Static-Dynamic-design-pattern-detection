package chainpatterns2;

abstract class Logger {
    public static final int INFO = 1;
    public static final int WARN = 2;
    public static final int ERROR = 3;

    protected int level;
    protected Logger next;

    public Logger(int level) {
        this.level = level;
    }

    public void setNext(Logger next) {
        this.next = next;
    }

    public void log(int level, String message) {
        if (this.level == level) {
            write(message);
        } else if (next != null) {
            next.log(level, message);
        }
    }

    protected abstract void write(String message);
}

class InfoLogger extends Logger {
    public InfoLogger() {
        super(INFO);
    }

    protected void write(String message) {
        System.out.println("INFO: " + message);
    }
}

class WarnLogger extends Logger {
    public WarnLogger() {
        super(WARN);
    }

    protected void write(String message) {
        System.out.println("WARN: " + message);
    }
}

class ErrorLogger extends Logger {
    public ErrorLogger() {
        super(ERROR);
    }

    protected void write(String message) {
        System.out.println("ERROR: " + message);
    }
}

public class ChainDemo2 {
    public static void main(String[] args) {
        Logger info = new InfoLogger();
        Logger warn = new WarnLogger();
        Logger error = new ErrorLogger();

        info.setNext(warn);
        warn.setNext(error);

        info.log(Logger.INFO, "Application started");
        info.log(Logger.WARN, "Low memory");
        info.log(Logger.ERROR, "Null pointer exception");
    }
}
