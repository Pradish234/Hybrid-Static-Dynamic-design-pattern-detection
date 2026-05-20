package decoratorpatterns8;

interface Stream {
    void write(byte[] data);
}

class MemoryStream implements Stream {
    public void write(byte[] data) {
        System.out.println("Writing " + data.length + " bytes to memory");
    }
}

abstract class StreamDecorator implements Stream {
    protected final Stream stream;

    protected StreamDecorator(Stream stream) {
        this.stream = stream;
    }

    public void write(byte[] data) {
        stream.write(data);
    }
}

class BufferedStream extends StreamDecorator {
    public BufferedStream(Stream stream) {
        super(stream);
    }

    public void write(byte[] data) {
        System.out.println("Buffering data");
        super.write(data);
    }
}

class ChecksumStream extends StreamDecorator {
    public ChecksumStream(Stream stream) {
        super(stream);
    }

    public void write(byte[] data) {
        int sum = 0;
        for (byte b : data) {
            sum += b;
        }
        System.out.println("Checksum=" + sum);
        super.write(data);
    }
}

public class DecoratorDemo8 {
    public static void main(String[] args) {
        Stream s = new MemoryStream();
        s = new BufferedStream(new ChecksumStream(s));
        s.write(new byte[] {1, 2, 3});
    }
}
