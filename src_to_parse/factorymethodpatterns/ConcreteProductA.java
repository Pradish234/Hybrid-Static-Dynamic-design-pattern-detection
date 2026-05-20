package factorymethodpattern;

public class ConcreteProductA implements IProduct {

    @Override
    public void use() {
        System.out.println("Using ConcreteProductA");
    }
}
