package abstractfactorypatterns6;

public class CarEngine implements Engine {
    @Override
    public void start() {
        System.out.println("Car engine starting");
    }
}