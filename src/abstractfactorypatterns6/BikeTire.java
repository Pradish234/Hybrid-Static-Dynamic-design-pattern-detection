package abstractfactorypatterns6;

public class BikeTire implements Tire {
    @Override
    public void rotate() {
        System.out.println("Bike tire rotating");
    }
}