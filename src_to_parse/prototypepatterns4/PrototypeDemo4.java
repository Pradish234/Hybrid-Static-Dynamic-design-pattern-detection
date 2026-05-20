package prototypepatterns4;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String characterClass;
    private int level;

    public ConcretePrototypeA(String characterClass, int level) {
        this.characterClass = characterClass;
        this.level = level;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA: " + characterClass + " lvl " + level);
        return new ConcretePrototypeA(this.characterClass, this.level);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA: " + characterClass + " lvl " + level);
    }
}

class ConcretePrototypeB implements Prototype {

    private String characterClass;
    private int level;

    public ConcretePrototypeB(String characterClass, int level) {
        this.characterClass = characterClass;
        this.level = level;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB: " + characterClass + " lvl " + level);
        return new ConcretePrototypeB(this.characterClass, this.level);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB: " + characterClass + " lvl " + level);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering hero prototype: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Hero prototype missing: " + key);
            return null;
        }
        System.out.println("Cloning hero using key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo4 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA warrior = new ConcretePrototypeA("Warrior", 5);
        ConcretePrototypeB mage = new ConcretePrototypeB("Mage", 7);

        registry.addPrototype("warrior-base", warrior);
        registry.addPrototype("mage-base", mage);

        Prototype warriorClone = registry.getClone("warrior-base");
        if (warriorClone != null) warriorClone.display();

        Prototype mageClone = registry.getClone("mage-base");
        if (mageClone != null) mageClone.display();
    }
}
