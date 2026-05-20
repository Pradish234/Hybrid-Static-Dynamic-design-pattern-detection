package prototypepatterns2;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String name;

    public ConcretePrototypeA(String name) {
        this.name = name;
    }

    public void setName(String n) {
        this.name = n;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA with name " + name);
        return new ConcretePrototypeA(this.name);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA name = " + name);
    }
}

class ConcretePrototypeB implements Prototype {

    private String name;

    public ConcretePrototypeB(String name) {
        this.name = name;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB with name " + name);
        return new ConcretePrototypeB(this.name);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB name = " + name);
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
            System.out.println("No prototype found for key: " + key);
            return null;
        }
        System.out.println("Cloning from registry for key = " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo2 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA protoA = new ConcretePrototypeA("Basic");
        ConcretePrototypeB protoB = new ConcretePrototypeB("Premium");

        registry.addPrototype("basic-plan", protoA);
        registry.addPrototype("premium-plan", protoB);

        Prototype c1 = registry.getClone("basic-plan");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("premium-plan");
        if (c2 != null) c2.display();
    }
}
