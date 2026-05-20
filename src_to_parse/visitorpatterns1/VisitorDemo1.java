package visitorpatterns1;

interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}

interface ShoppingCartVisitor {
    int visit(Book book);
    int visit(Fruit fruit);
}

class Book implements ItemElement {
    private final int price;
    private final String isbn;

    public Book(int price, String isbn) {
        this.price = price;
        this.isbn = isbn;
    }

    public int getPrice() {
        return price;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class Fruit implements ItemElement {
    private final int pricePerKg;
    private final int weightInKg;
    private final String name;

    public Fruit(int pricePerKg, int weightInKg, String name) {
        this.pricePerKg = pricePerKg;
        this.weightInKg = weightInKg;
        this.name = name;
    }

    public int getPricePerKg() {
        return pricePerKg;
    }

    public int getWeightInKg() {
        return weightInKg;
    }

    public String getName() {
        return name;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}

class PriceCalculatorVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(Book book) {
        int cost = book.getPrice();
        System.out.println("Book ISBN: " + book.getIsbn() + " cost = " + cost);
        return cost;
    }

    @Override
    public int visit(Fruit fruit) {
        int cost = fruit.getPricePerKg() * fruit.getWeightInKg();
        System.out.println(fruit.getName() + " cost = " + cost);
        return cost;
    }
}

public class VisitorDemo1 {

    private static int calculateTotal(ItemElement[] items, ShoppingCartVisitor visitor) {
        int sum = 0;
        for (ItemElement item : items) {
            sum += item.accept(visitor);
        }
        return sum;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
                new Book(400, "ISBN-111"),
                new Book(800, "ISBN-222"),
                new Fruit(100, 2, "Apple"),
                new Fruit(50, 3, "Banana")
        };

        ShoppingCartVisitor visitor = new PriceCalculatorVisitor();
        int total = calculateTotal(items, visitor);
        System.out.println("Total cost = " + total);
    }
}
