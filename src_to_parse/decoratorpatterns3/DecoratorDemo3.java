package decoratorpatterns3;

interface DataSource {
    void write(String data);
}

class FileDataSource implements DataSource {
    public void write(String data) {
        System.out.println("Writing to file: " + data);
    }
}

abstract class DataSourceDecorator implements DataSource {
    protected final DataSource source;

    protected DataSourceDecorator(DataSource source) {
        this.source = source;
    }

    public void write(String data) {
        source.write(data);
    }
}

class EncryptionDecorator extends DataSourceDecorator {
    public EncryptionDecorator(DataSource source) {
        super(source);
    }

    public void write(String data) {
        String encrypted = "ENC(" + data + ")";
        System.out.println("Encrypting data");
        super.write(encrypted);
    }
}

class CompressionDecorator extends DataSourceDecorator {
    public CompressionDecorator(DataSource source) {
        super(source);
    }

    public void write(String data) {
        String compressed = "ZIP(" + data + ")";
        System.out.println("Compressing data");
        super.write(compressed);
    }
}

public class DecoratorDemo3 {
    public static void main(String[] args) {
        DataSource source = new FileDataSource();
        source = new EncryptionDecorator(source);
        source = new CompressionDecorator(source);

        source.write("user=Pradish;role=admin");
    }
}
