package prototypepatterns7;

import java.util.HashMap;
import java.util.Map;

interface Prototype {
    Prototype clonePrototype();
    void display();
}

class ConcretePrototypeA implements Prototype {

    private String channel;
    private String template;

    public ConcretePrototypeA(String channel, String template) {
        this.channel = channel;
        this.template = template;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA notification: " + channel);
        return new ConcretePrototypeA(this.channel, this.template);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA channel = " + channel + ", template = " + template);
    }
}

class ConcretePrototypeB implements Prototype {

    private String channel;
    private String template;

    public ConcretePrototypeB(String channel, String template) {
        this.channel = channel;
        this.template = template;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB notification: " + channel);
        return new ConcretePrototypeB(this.channel, this.template);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB channel = " + channel + ", template = " + template);
    }
}

class PrototypeRegistry {

    private final Map<String, Prototype> cache = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        System.out.println("Registering notification: " + key);
        cache.put(key, prototype);
    }

    public Prototype getClone(String key) {
        Prototype proto = cache.get(key);
        if (proto == null) {
            System.out.println("Notification prototype missing: " + key);
            return null;
        }
        System.out.println("Cloning notification with key: " + key);
        return proto.clonePrototype();
    }
}

public class PrototypeDemo7 {

    public static void main(String[] args) {
        PrototypeRegistry registry = new PrototypeRegistry();

        ConcretePrototypeA email = new ConcretePrototypeA("EMAIL", "Hello, {user}");
        ConcretePrototypeB sms = new ConcretePrototypeB("SMS", "Hi {user}, OTP is {code}");

        registry.addPrototype("email-basic", email);
        registry.addPrototype("sms-otp", sms);

        Prototype c1 = registry.getClone("email-basic");
        if (c1 != null) c1.display();

        Prototype c2 = registry.getClone("sms-otp");
        if (c2 != null) c2.display();
    }
}
