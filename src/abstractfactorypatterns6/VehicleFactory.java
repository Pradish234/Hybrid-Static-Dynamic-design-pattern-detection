package abstractfactorypatterns6;

public interface VehicleFactory {
    Engine createEngine();
    Tire createTire();
}