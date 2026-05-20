package factorymethodpatterns;

public class ConcreteCreatorA extends Creator {

    @Override
    protected IProduct factoryMethod() {
        System.out.println("ConcreteCreatorA creating ConcreteProductA");
        return new ConcreteProductA();
    }
}
