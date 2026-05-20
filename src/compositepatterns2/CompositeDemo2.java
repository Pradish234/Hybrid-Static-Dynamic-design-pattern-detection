package compositepatterns2;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String name;

    Leaf(String name) {
        this.name = name;
    }

    public void operation() {
        System.out.println("Drawing widget: " + name);
    }
}

class CompositeNode implements Component {
    private final String name;
    private final List<Component> children = new ArrayList<>();

    CompositeNode(String name) {
        this.name = name;
    }

    public void add(Component c) {
        children.add(c);
    }

    public void operation() {
        System.out.println("Container: " + name);
        for (Component c : children) {
            c.operation();
        }
    }
}

public class CompositeDemo2 {
    public static void main(String[] args) {
        CompositeNode window = new CompositeNode("MainWindow");
        CompositeNode panel = new CompositeNode("SidePanel");

        Leaf button = new Leaf("OKButton");
        Leaf label = new Leaf("TitleLabel");
        Leaf textbox = new Leaf("SearchBox");

        panel.add(button);
        panel.add(textbox);
        window.add(label);
        window.add(panel);

        window.operation();
    }
}
