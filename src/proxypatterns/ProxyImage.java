package proxypatterns;

public class ProxyImage implements Image {

    private final String filename;
    private RealImage realImage;
    private boolean accessGranted;

    public ProxyImage(String filename, boolean accessGranted) {
        this.filename = filename;
        this.accessGranted = accessGranted;
    }

    @Override
    public void display() {
        if (!accessGranted) {
            System.out.println("Access denied: cannot display " + filename);
            return;
        }

        if (realImage == null) {
            realImage = new RealImage(filename);  // lazy creation
        }

        realImage.display();
    }
}
