package abstractfactorypatterns6;

public class CarTire implements Tire {
    @Override
    public void rotate() {
        System.out.println("Car tire rotating");
    }
}
