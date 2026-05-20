package prototypepatterns1;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private int value;

    public ConcretePrototypeA(int value) {
        this.value = value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA with value " + value);
        return new ConcretePrototypeA(this.value);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA value = " + value);
    }
}

class ConcretePrototypeB implements Prototype {

    private int value;

    public ConcretePrototypeB(int value) {
        this.value = value;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB with value " + value);
        return new ConcretePrototypeB(this.value);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB value = " + value);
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
        System.out.println("Cloning from registry using key = " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo1 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA protoA = new ConcretePrototypeA(10);
        ConcretePrototypeB protoB = new ConcretePrototypeB(50);

        registry.addPrototype("small", protoA);
        registry.addPrototype("large", protoB);

        Prototype clone1 = registry.getClone("small");
        if (clone1 != null) {
            clone1.display();
        }

        Prototype clone2 = registry.getClone("large");
        if (clone2 != null) {
            clone2.display();
        }
    }
}
