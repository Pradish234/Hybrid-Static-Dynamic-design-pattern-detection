package prototypepatterns3;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private double price;

    public ConcretePrototypeA(double price) {
        this.price = price;
    }

    public void setPrice(double p) {
        this.price = p;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA with price " + price);
        return new ConcretePrototypeA(this.price);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA price = " + price);
    }
}

class ConcretePrototypeB implements Prototype {

    private double price;

    public ConcretePrototypeB(double price) {
        this.price = price;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB with price " + price);
        return new ConcretePrototypeB(this.price);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB price = " + price);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering prototype with key = " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("No prototype for key: " + key);
            return null;
        }
        System.out.println("Cloning prototype from key = " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo3 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA protoA = new ConcretePrototypeA(199.99);
        ConcretePrototypeB protoB = new ConcretePrototypeB(499.50);

        registry.addPrototype("standard", protoA);
        registry.addPrototype("deluxe", protoB);

        Prototype cloneA1 = registry.getClone("standard");
        if (cloneA1 != null) cloneA1.display();

        Prototype cloneB1 = registry.getClone("deluxe");
        if (cloneB1 != null) cloneB1.display();

        // Another clone from same registry entry
        Prototype cloneA2 = registry.getClone("standard");
        if (cloneA2 != null) cloneA2.display();
    }
}
