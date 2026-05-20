package prototypepatterns5;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String templateName;

    public ConcretePrototypeA(String templateName) {
        this.templateName = templateName;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA template: " + templateName);
        return new ConcretePrototypeA(this.templateName);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA template = " + templateName);
    }
}

class ConcretePrototypeB implements Prototype {

    private String templateName;

    public ConcretePrototypeB(String templateName) {
        this.templateName = templateName;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB template: " + templateName);
        return new ConcretePrototypeB(this.templateName);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB template = " + templateName);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering template: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("No template found for: " + key);
            return null;
        }
        System.out.println("Cloning template with key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo5 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA letter = new ConcretePrototypeA("Letter Template");
        ConcretePrototypeB report = new ConcretePrototypeB("Report Template");

        registry.addPrototype("letter", letter);
        registry.addPrototype("report", report);

        Prototype c1 = registry.getClone("letter");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("report");
        if (c2 != null) c2.display();
    }
}
