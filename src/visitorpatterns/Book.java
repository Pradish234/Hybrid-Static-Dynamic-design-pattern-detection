package visitorpatterns;

public class Book implements ItemElement {

    private final String isbn;
    private final int price;

    public Book(String isbn, int price) {
        this.isbn = isbn;
        this.price = price;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getPrice() {
        return price;
    }

    @Override
    public int accept(ShoppingCartVisitor visitor) {
        return visitor.visit(this);
    }
}
