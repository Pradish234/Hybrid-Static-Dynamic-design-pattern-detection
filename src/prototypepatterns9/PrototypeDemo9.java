package prototypepatterns9;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String model;
    private int seats;

    public ConcretePrototypeA(String model, int seats) {
        this.model = model;
        this.seats = seats;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA vehicle: " + model);
        return new ConcretePrototypeA(this.model, this.seats);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA vehicle model = " + model + ", seats = " + seats);
    }
}

class ConcretePrototypeB implements Prototype {

    private String model;
    private int seats;

    public ConcretePrototypeB(String model, int seats) {
        this.model = model;
        this.seats = seats;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB vehicle: " + model);
        return new ConcretePrototypeB(this.model, this.seats);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB vehicle model = " + model + ", seats = " + seats);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering vehicle prototype: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Vehicle prototype not found: " + key);
            return null;
        }
        System.out.println("Cloning vehicle for key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo9 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA sedan = new ConcretePrototypeA("Sedan", 4);
        ConcretePrototypeB suv = new ConcretePrototypeB("SUV", 7);

        registry.addPrototype("sedan-basic", sedan);
        registry.addPrototype("suv-family", suv);

        Prototype c1 = registry.getClone("sedan-basic");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("suv-family");
        if (c2 != null) c2.display();
    }
}
