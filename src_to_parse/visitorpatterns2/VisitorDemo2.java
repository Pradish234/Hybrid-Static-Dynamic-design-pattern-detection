package visitorpatterns2;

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

class DiscountVisitor implements ShoppingCartVisitor {
    @Override
    public int visit(Book book) {
        int price = book.getPrice();
        int discounted = price > 500 ? price - 50 : price;
        System.out.println("Book ISBN: " + book.getIsbn()
                + " original=" + price + " discounted=" + discounted);
        return discounted;
    }

    @Override
    public int visit(Fruit fruit) {
        int cost = fruit.getPricePerKg() * fruit.getWeightInKg();
        int discounted = cost > 200 ? cost - 10 : cost;
        System.out.println(fruit.getName()
                + " original=" + cost + " discounted=" + discounted);
        return discounted;
    }
}

public class VisitorDemo2 {

    private static int calculateTotal(ItemElement[] items, ShoppingCartVisitor visitor) {
        int sum = 0;
        for (ItemElement item : items) {
            sum += item.accept(visitor);
        }
        return sum;
    }

    public static void main(String[] args) {
        ItemElement[] items = new ItemElement[] {
                new Book(400, "ISBN-333"),
                new Book(800, "ISBN-444"),
                new Fruit(100, 2, "Orange"),
                new Fruit(100, 3, "Mango")
        };

        ShoppingCartVisitor discountVisitor = new DiscountVisitor();
        int total = calculateTotal(items, discountVisitor);
        System.out.println("Total discounted cost = " + total);
    }
}
