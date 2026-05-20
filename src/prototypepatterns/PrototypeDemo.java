package prototypepatterns;

public class PrototypeDemo {

    public static void main(String[] args) {

        PrototypeRegistry registry = new PrototypeRegistry();

        // create base prototypes
        ConcretePrototypeA protoA = new ConcretePrototypeA("Alpha", 10);
        ConcretePrototypeB protoB = new ConcretePrototypeB("Heavy", 50.0);

        // register them
        registry.addPrototype("A", protoA);
        registry.addPrototype("B", protoB);

        System.out.println("=== First clone of A ===");
        Prototype clone1 = registry.getClone("A");
        if (clone1 != null) {
            clone1.display();
        }

        System.out.println("\n=== Second clone of A (independent object) ===");
        Prototype clone2 = registry.getClone("A");
        if (clone2 instanceof ConcretePrototypeA) {
            ((ConcretePrototypeA) clone2).setValue(99);
        }
        if (clone2 != null) {
            clone2.display();
        }

        System.out.println("\n=== Clone of B ===");
        Prototype cloneB = registry.getClone("B");
        if (cloneB != null) {
            cloneB.display();
        }
    }
}
