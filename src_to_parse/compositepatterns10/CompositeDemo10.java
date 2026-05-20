package compositepatterns10;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String tag;

    Leaf(String tag) {
        this.tag = tag;
    }

    public void operation() {
        System.out.println("Leaf element: <" + tag + ">");
    }
}

class CompositeNode implements Component {
    private final String tag;
    private final List<Component> children = new ArrayList<>();

    CompositeNode(String tag) {
        this.tag = tag;
    }

    public void add(Component c) {
        children.add(c);
    }

    public void operation() {
        System.out.println("Composite element: <" + tag + ">");
        for (Component c : children) {
            c.operation();
        }
    }
}

public class CompositeDemo10 {
    public static void main(String[] args) {
        CompositeNode html = new CompositeNode("html");
        CompositeNode body = new CompositeNode("body");
        CompositeNode div = new CompositeNode("div");

        Leaf p = new Leaf("p");
        Leaf span = new Leaf("span");

        div.add(p);
        div.add(span);
        body.add(div);
        html.add(body);

        html.operation();
    }
}
