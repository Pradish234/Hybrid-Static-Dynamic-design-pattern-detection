package prototypepatterns;

public class ConcretePrototypeB implements Prototype {

    private String category;
    private double weight;

    public ConcretePrototypeB(String category, double weight) {
        this.category = category;
        this.weight = weight;
    }

    @Override
    public Prototype clonePrototype() {
        System.out.println("Cloning ConcretePrototypeB...");
        return new ConcretePrototypeB(this.category, this.weight);
    }

    @Override
    public void display() {
        System.out.println("ConcretePrototypeB { category = " + category + ", weight = " + weight + " }");
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
}
