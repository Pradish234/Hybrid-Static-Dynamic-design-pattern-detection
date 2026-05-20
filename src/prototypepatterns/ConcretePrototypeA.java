package prototypepatterns;

public class ConcretePrototypeA implements Prototype {

    private String name;
    private int value;

    public ConcretePrototypeA(String name, int value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeA...");
        return new ConcretePrototypeA(this.name, this.value);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeA { name = " + name + ", value = " + value + " }");
    }

    public void setValue(int value) {
        this.value = value;
    }
}
