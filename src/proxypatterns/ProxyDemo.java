package proxypatterns;

public class ProxyDemo {

    public static void main(String[] args) {

        System.out.println("=== Attempt with NO access ===");
        Image img1 = new ProxyImage("secret_photo.png", false);
        img1.display();

        System.out.println("\n=== Attempt WITH access ===");
        Image img2 = new ProxyImage("public_photo.png", true);
        img2.display();    // first time: loads + displays
        img2.display();    // second time: uses already loaded RealImage
    }
}
