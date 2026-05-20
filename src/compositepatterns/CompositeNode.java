package compositepatterns;

import java.util.ArrayList;
import java.util.List;

public class CompositeNode implements Component {

    private final String name;
    private final List<Component> children = new ArrayList<>();

    public CompositeNode(String name) {
        this.name = name;
    }

    public void add(Component child) {
        if (child != null && !children.contains(child)) {
            children.add(child);
        }
    }

    public void remove(Component child) {
        children.remove(child);
    }

    @Override
    public void operation() {
        System.out.println("Composite: " + name);
        for (Component c : children) {
            c.operation();
        }
    }
}
