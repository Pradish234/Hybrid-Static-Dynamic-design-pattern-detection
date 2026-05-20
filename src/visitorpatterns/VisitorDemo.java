package visitorpatterns;

public class VisitorDemo {

    public static void main(String[] args) {

        ItemElement[] items = new ItemElement[] {
                new Book("ISBN-111", 400),
                new Book("ISBN-222", 800),
                new Fruit("Apple", 100, 2),
                new Fruit("Banana", 50, 3)
        };

        System.out.println("=== Total price (no discount) ===");
        int total = calculateTotal(items, new PriceCalculatorVisitor());
        System.out.println("Total cost = " + total);

        System.out.println("\n=== Total price (with discount visitor) ===");
        int discountedTotal = calculateTotal(items, new DiscountVisitor());
        System.out.println("Discounted total = " + discountedTotal);
    }

    private static int calculateTotal(ItemElement[] items, ShoppingCartVisitor visitor) {
        int sum = 0;
        for (ItemElement item : items) {
            sum += item.accept(visitor);
        }
        return sum;
    }
}
