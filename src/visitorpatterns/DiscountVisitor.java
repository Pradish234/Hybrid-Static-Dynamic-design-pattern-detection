package visitorpatterns;

public class DiscountVisitor implements ShoppingCartVisitor {

    @Override
    public int visit(Book book) {
        int price = book.getPrice();
        int discount = price > 500 ? 50 : 0;
        int finalPrice = price - discount;
        System.out.println("Book ISBN: " + book.getIsbn() +
                " original = " + price + ", discount = " + discount +
                ", final = " + finalPrice);
        return finalPrice;
    }

    @Override
    public int visit(Fruit fruit) {
        int base = fruit.getPricePerKg() * fruit.getWeightInKg();
        int discount = fruit.getWeightInKg() >= 2 ? 10 : 0;
        int finalPrice = base - discount;
        System.out.println("Fruit: " + fruit.getName() +
                " base = " + base + ", discount = " + discount +
                ", final = " + finalPrice);
        return finalPrice;
    }
}
