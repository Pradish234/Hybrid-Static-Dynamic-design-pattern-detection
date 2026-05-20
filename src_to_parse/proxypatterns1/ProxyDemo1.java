package proxypatterns1;

interface Image {
    void display();
}

class RealImage implements Image {

    private String filename;

    public RealImage(String filename) {
        this.filename = filename;
        System.out.println("Loading image from disk: " + filename);
    }

    @Override
    public void display() {
        System.out.println("Displaying RealImage: " + filename);
    }
}

class ProxyImage implements Image {

    private RealImage realImage;
    private String filename;

    public ProxyImage(String filename) {
        this.filename = filename;
    }

    @Override
    public void display() {
        System.out.println("ProxyImage: checking if RealImage exists");

        if (realImage == null) {
            realImage = new RealImage(filename);
        }

        realImage.display();
    }
}

public class ProxyDemo1 {

    public static void main(String[] args) {
        Image img = new ProxyImage("photo1.png");
        img.display();
        img.display();
    }
}
