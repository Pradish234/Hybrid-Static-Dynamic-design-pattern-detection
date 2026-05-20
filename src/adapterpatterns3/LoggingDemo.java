package adapterpatterns3;

public class LoggingDemo {
    public static void main(String[] args) {
        Logger console = new ConsoleLogger();
        console.log("Hello from console");

        Logger file = new FileLoggerAdapter(new LegacyFileWriter());
        file.log("Hello from file");
    }
}