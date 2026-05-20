package prototypepatterns6;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String primaryColor;
    private String secondaryColor;

    public ConcretePrototypeA(String primaryColor, String secondaryColor) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA theme: " + primaryColor + "/" + secondaryColor);
        return new ConcretePrototypeA(this.primaryColor, this.secondaryColor);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA theme = " + primaryColor + " - " + secondaryColor);
    }
}

class ConcretePrototypeB implements Prototype {

    private String primaryColor;
    private String secondaryColor;

    public ConcretePrototypeB(String primaryColor, String secondaryColor) {
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB theme: " + primaryColor + "/" + secondaryColor);
        return new ConcretePrototypeB(this.primaryColor, this.secondaryColor);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB theme = " + primaryColor + " - " + secondaryColor);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering theme: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Theme not found: " + key);
            return null;
        }
        System.out.println("Cloning theme with key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo6 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA darkTheme = new ConcretePrototypeA("Black", "Gray");
        ConcretePrototypeB lightTheme = new ConcretePrototypeB("White", "Blue");

        registry.addPrototype("dark", darkTheme);
        registry.addPrototype("light", lightTheme);

        Prototype c1 = registry.getClone("dark");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("light");
        if (c2 != null) c2.display();
    }
}
