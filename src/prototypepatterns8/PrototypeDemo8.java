package prototypepatterns8;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String shapeType;
    private int size;

    public ConcretePrototypeA(String shapeType, int size) {
        this.shapeType = shapeType;
        this.size = size;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA shape: " + shapeType);
        return new ConcretePrototypeA(this.shapeType, this.size);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA shape = " + shapeType + ", size = " + size);
    }
}

class ConcretePrototypeB implements Prototype {

    private String shapeType;
    private int size;

    public ConcretePrototypeB(String shapeType, int size) {
        this.shapeType = shapeType;
        this.size = size;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB shape: " + shapeType);
        return new ConcretePrototypeB(this.shapeType, this.size);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB shape = " + shapeType + ", size = " + size);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering shape prototype: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Shape prototype not found: " + key);
            return null;
        }
        System.out.println("Cloning shape for key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo8 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA circle = new ConcretePrototypeA("Circle", 10);
        ConcretePrototypeB square = new ConcretePrototypeB("Square", 5);

        registry.addPrototype("circle-big", circle);
        registry.addPrototype("square-small", square);

        Prototype c1 = registry.getClone("circle-big");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("square-small");
        if (c2 != null) c2.display();
    }
}
