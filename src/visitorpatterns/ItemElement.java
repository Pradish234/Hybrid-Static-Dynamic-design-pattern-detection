package visitorpatterns;

public interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}
