package adapterpatterns3;

public class FileLoggerAdapter implements Logger {

    private final LegacyFileWriter fileWriter;

    public FileLoggerAdapter(LegacyFileWriter fileWriter) {
        this.fileWriter = fileWriter;
    }

    @Override
    public void log(String message) {
        fileWriter.writeLine(message);
    }
}