package visitorpattern;

public interface ItemElement {
    int accept(ShoppingCartVisitor visitor);
}
