package prototypepatterns10;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String role;
    private boolean active;

    public ConcretePrototypeA(String role, boolean active) {
        this.role = role;
        this.active = active;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA profile: " + role);
        return new ConcretePrototypeA(this.role, this.active);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA profile role = " + role + ", active = " + active);
    }
}

class ConcretePrototypeB implements Prototype {

    private String role;
    private boolean active;

    public ConcretePrototypeB(String role, boolean active) {
        this.role = role;
        this.active = active;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB profile: " + role);
        return new ConcretePrototypeB(this.role, this.active);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB profile role = " + role + ", active = " + active);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering profile prototype: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Profile prototype missing: " + key);
            return null;
        }
        System.out.println("Cloning profile with key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo10 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA admin = new ConcretePrototypeA("ADMIN", true);
        ConcretePrototypeB guest = new ConcretePrototypeB("GUEST", false);

        registry.addPrototype("admin-profile", admin);
        registry.addPrototype("guest-profile", guest);

        Prototype c1 = registry.getClone("admin-profile");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("guest-profile");
        if (c2 != null) c2.display();
    }
}
