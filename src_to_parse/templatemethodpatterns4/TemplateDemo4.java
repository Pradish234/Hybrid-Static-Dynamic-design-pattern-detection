package templatemethodpatterns4;

abstract class FileParser {
    public final void parse() {
        openFile();
        readData();
        processData();
        closeFile();
    }

    protected void openFile() {
        System.out.println("Opening file...");
    }

    protected abstract void readData();
    protected abstract void processData();

    protected void closeFile() {
        System.out.println("Closing file...");
    }
}

class CsvParser extends FileParser {
    @Override
    protected void readData() {
        System.out.println("Reading CSV data");
    }

    @Override
    protected void processData() {
        System.out.println("Processing CSV data");
    }
}

class JsonParser extends FileParser {
    @Override
    protected void readData() {
        System.out.println("Reading JSON data");
    }

    @Override
    protected void processData() {
        System.out.println("Processing JSON data");
    }
}

public class TemplateDemo4 {
    public static void main(String[] args) {
        FileParser csv = new CsvParser();
        csv.parse();

        FileParser json = new JsonParser();
        json.parse();
    }
}
