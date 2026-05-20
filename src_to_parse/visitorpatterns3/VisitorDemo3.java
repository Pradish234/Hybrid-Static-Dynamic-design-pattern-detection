package visitorpatterns3;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(Electronics electronics);
    int visit(Grocery grocery);
}

class Electronics implements ItemElement {
    private final int price;
    private final String model;

    public Electronics(int price, String model) {
        this.price = price;
        this.model = model;
    }

    public int getPrice() {
        return price;
    }

    public String getModel() {
        return model;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Grocery implements ItemElement {
    private final int price;
    private final String name;

    public Grocery(int price, String name) {
        this.price = price;
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class InvoiceVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(Electronics electronics) {
        System.out.println("Electronics model " + electronics.getModel()
                + " price = " + electronics.getPrice());
        return electronics.getPrice();
    }

    @Override
    public int visit(Grocery grocery) {
        System.out.println("Grocery " + grocery.getName()
                + " price = " + grocery.getPrice());
        return grocery.getPrice();
    }
}

public class VisitorDemo3 {

    private static int generateInvoice(ItemElement[] items, ShoppingCartVisitor visitor) {
        int sum = 0;
        for (ItemElement item : items) {
            sum += item.accept(visitor);
        }
        return sum;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
                new Electronics(15000, "Laptop-X"),
                new Electronics(8000, "Phone-Y"),
                new Grocery(200, "Rice"),
                new Grocery(100, "Sugar")
        };

        ShoppingCartVisitor invoiceVisitor = new InvoiceVisitor();
        int total = generateInvoice(items, invoiceVisitor);
        System.out.println("Total invoice = " + total);
    }
}
