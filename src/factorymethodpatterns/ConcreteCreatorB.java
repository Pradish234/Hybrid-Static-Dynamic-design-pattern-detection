package factorymethodpatterns;

public class ConcreteCreatorB extends Creator {

    @Override
    protected IProduct factoryMethod() {
        System.out.println("ConcreteCreatorB creating ConcreteProductB");
        return new ConcreteProductB();
    }
}
