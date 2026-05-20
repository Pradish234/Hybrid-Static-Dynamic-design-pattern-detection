package abstractfactorypatterns6;

public class VehicleDemo {
    public static void main(String[] args) {
        VehicleFactory factory = new CarFactory(); // or BikeFactory
        Engine engine = factory.createEngine();
        Tire tire = factory.createTire();

        engine.start();
        tire.rotate();
    }
}