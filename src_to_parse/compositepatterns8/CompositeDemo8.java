package compositepatterns8;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String productName;

    Leaf(String productName) {
        this.productName = productName;
    }

    public void operation() {
        System.out.println("Product: " + productName);
    }
}

class CompositeNode implements Component {
    private final String categoryName;
    private final List<Component> items = new ArrayList<>();

    CompositeNode(String categoryName) {
        this.categoryName = categoryName;
    }

    public void add(Component c) {
        items.add(c);
    }

    public void operation() {
        System.out.println("Category: " + categoryName);
        for (Component c : items) {
            c.operation();
        }
    }
}

public class CompositeDemo8 {
    public static void main(String[] args) {
        CompositeNode electronics = new CompositeNode("Electronics");
        CompositeNode phones = new CompositeNode("Phones");
        CompositeNode laptops = new CompositeNode("Laptops");

        Leaf p1 = new Leaf("Android Phone");
        Leaf p2 = new Leaf("iPhone");
        Leaf l1 = new Leaf("Gaming Laptop");

        phones.add(p1);
        phones.add(p2);
        laptops.add(l1);

        electronics.add(phones);
        electronics.add(laptops);

        electronics.operation();
    }
}
