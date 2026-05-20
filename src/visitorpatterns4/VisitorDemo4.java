package visitorpatterns4;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(Engine engine);
    int visit(Tire tire);
}

class Engine implements ItemElement {
    private final int serviceCost;

    public Engine(int serviceCost) {
        this.serviceCost = serviceCost;
    }

    public int getServiceCost() {
        return serviceCost;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Tire implements ItemElement {
    private final int serviceCost;

    public Tire(int serviceCost) {
        this.serviceCost = serviceCost;
    }

    public int getServiceCost() {
        return serviceCost;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class ServiceCostVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(Engine engine) {
        System.out.println("Engine service cost = " + engine.getServiceCost());
        return engine.getServiceCost();
    }

    @Override
    public int visit(Tire tire) {
        System.out.println("Tire service cost = " + tire.getServiceCost());
        return tire.getServiceCost();
    }
}

public class VisitorDemo4 {

    private static int calculateService(ItemElement[] elements, ShoppingCartVisitor visitor) {
        int total = 0;
        for (ItemElement e : elements) {
            total += e.accept(visitor);
        }
        return total;
    }

    public static void main(String[] args) {
        ItemElement[] parts = new ItemElement[] {
                new Engine(5000),
                new Tire(800),
                new Tire(800),
                new Tire(800),
                new Tire(800)
        };

        ShoppingCartVisitor serviceVisitor = new ServiceCostVisitor();
        int total = calculateService(parts, serviceVisitor);
        System.out.println("Total service cost = " + total);
    }
}
