package factorymethodpatterns5;

interface Pizza {
    void bake();
}

class VegPizza implements Pizza {
    @Override
    public void bake() {
        System.out.println("VegPizza: baking veg pizza");
    }
}

class NonVegPizza implements Pizza {
    @Override
    public void bake() {
        System.out.println("NonVegPizza: baking non-veg pizza");
    }
}

abstract class PizzaStore {
    public abstract Pizza createPizza();

    public void orderPizza() {
        Pizza p = createPizza();
        p.bake();
    }
}

class VegPizzaStore extends PizzaStore {
    @Override
    public Pizza createPizza() {
        Pizza p = new VegPizza();
        p.bake();
        return p;
    }
}

class NonVegPizzaStore extends PizzaStore {
    @Override
    public Pizza createPizza() {
        Pizza p = new NonVegPizza();
        p.bake();
        return p;
    }
}

public class FactoryMethodDemo5 {
    public static void main(String[] args) {
        PizzaStore vegStore = new VegPizzaStore();
        PizzaStore nonVegStore = new NonVegPizzaStore();

        vegStore.orderPizza();
        nonVegStore.orderPizza();
    }
}
