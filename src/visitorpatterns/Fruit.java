package visitorpatterns;

public class Fruit implements ItemElement {

    private final String name;
    private final int pricePerKg;
    private final int weightInKg;

    public Fruit(String name, int pricePerKg, int weightInKg) {
        this.name = name;
        this.pricePerKg = pricePerKg;
        this.weightInKg = weightInKg;
    }

    public String getName() {
        return name;
    }

    public int getPricePerKg() {
        return pricePerKg;
    }

    public int getWeightInKg() {
        return weightInKg;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}
