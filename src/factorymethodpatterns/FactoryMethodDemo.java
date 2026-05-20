package factorymethodpatterns;

public class FactoryMethodDemo {

    public static void main(String[] args) {

        System.out.println("=== Using ConcreteCreatorA ===");
        Creator creatorA = new ConcreteCreatorA();
        IProduct productA = creatorA.createProduct();
        productA.use();
        creatorA.doSomethingWithProduct();

        System.out.println("\n=== Using ConcreteCreatorB ===");
        Creator creatorB = new ConcreteCreatorB();
        IProduct productB = creatorB.createProduct();
        productB.use();
        creatorB.doSomethingWithProduct();
    }
}
