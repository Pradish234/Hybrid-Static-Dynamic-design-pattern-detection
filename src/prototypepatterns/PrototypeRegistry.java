package prototypepatterns;

import java.util.HashMap;
import java.util.Map;

public class PrototypeRegistry {

    private final Map<String, Prototype> registry = new HashMap<>();

    public void addPrototype(String key, Prototype prototype) {
        if (key != null && prototype != null) {
            registry.put(key, prototype);
        }
    }

    public Prototype getClone(String key) {
        Prototype proto = registry.get(key);
        if (proto == null) {
            System.out.println("No prototype found for key: " + key);
            return null;
        }
        return proto.clonePrototype();
    }
}
