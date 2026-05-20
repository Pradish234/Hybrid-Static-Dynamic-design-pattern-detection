package factorymethodpatterns;

public abstract class Creator implements ICreator {

    protected IProduct currentProduct;  // for container-contained relation

    // Factory Method - subclasses decide which product to create
    protected abstract IProduct factoryMethod();

    @Override
    public IProduct createProduct() {
        currentProduct = factoryMethod();   // Field Write ⇒ Creator ◊− Product
        return currentProduct;
    }

    public void doSomethingWithProduct() {
        if (currentProduct != null) {
            System.out.println("Creator using current product:");
            currentProduct.use();
        } else {
            System.out.println("No product created yet.");
        }
    }
}
