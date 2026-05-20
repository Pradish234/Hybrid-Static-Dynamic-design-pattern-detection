package abstractfactorypatterns6;

public class BikeEngine implements Engine {
    @Override
    public void start() {
        System.out.println("Bike engine starting");
    }
}