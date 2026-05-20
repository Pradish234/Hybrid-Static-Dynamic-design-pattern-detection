package proxypatterns5;

interface Reader {
    void read();
}

class RealFileReader implements Reader {

    private String filename;

    public RealFileReader(String filename) {
        this.filename = filename;
        System.out.println("Opening file: " + filename);
    }

    @Override
    public void read() {
        System.out.println("Reading from file: " + filename);
    }
}

class FileReaderProxy implements Reader {

    private RealFileReader fileReader;
    private String filename;

    public FileReaderProxy(String filename) {
        this.filename = filename;
    }

    @Override
    public void read() {
        if (fileReader == null) {
            fileReader = new RealFileReader(filename);
        }
        fileReader.read();
    }
}

public class ProxyDemo5 {

    public static void main(String[] args) {
        Reader r = new FileReaderProxy("notes.txt");
        r.read();
        r.read();
    }
}
