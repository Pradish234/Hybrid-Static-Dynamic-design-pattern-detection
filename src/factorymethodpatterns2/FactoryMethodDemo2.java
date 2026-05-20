package factorymethodpatterns2;

interface Transport {
    void deliver();
}

class Truck implements Transport {
    @Override
    public void deliver() {
        System.out.println("Truck: delivering by land");
    }
}

class Ship implements Transport {
    @Override
    public void deliver() {
        System.out.println("Ship: delivering by sea");
    }
}

abstract class Logistics {
    public abstract Transport createTransport();

    public void planDelivery() {
        Transport t = createTransport(); // factory call
        t.deliver();                     // use product
    }
}

class RoadLogistics extends Logistics {
    @Override
    public Transport createTransport() {
        Transport t = new Truck();
        t.deliver();
        return t;
    }
}

class SeaLogistics extends Logistics {
    @Override
    public Transport createTransport() {
        Transport t = new Ship();
        t.deliver();
        return t;
    }
}

public class FactoryMethodDemo2 {
    public static void main(String[] args) {
        Logistics road = new RoadLogistics();
        Logistics sea = new SeaLogistics();

        road.planDelivery();
        sea.planDelivery();
    }
}
