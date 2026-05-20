package compositepatterns4;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String shapeName;

    Leaf(String shapeName) {
        this.shapeName = shapeName;
    }

    public void operation() {
        System.out.println("Drawing shape: " + shapeName);
    }
}

class CompositeNode implements Component {
    private final String groupName;
    private final List<Component> children = new ArrayList<>();

    CompositeNode(String groupName) {
        this.groupName = groupName;
    }

    public void add(Component c) {
        children.add(c);
    }

    public void operation() {
        System.out.println("Group: " + groupName);
        for (Component c : children) {
            c.operation();
        }
    }
}

public class CompositeDemo4 {
    public static void main(String[] args) {
        CompositeNode rootGroup = new CompositeNode("RootGroup");
        CompositeNode subGroup = new CompositeNode("SubGroup");

        Leaf line = new Leaf("Line");
        Leaf circle = new Leaf("Circle");
        Leaf rectangle = new Leaf("Rectangle");

        subGroup.add(line);
        subGroup.add(circle);
        rootGroup.add(subGroup);
        rootGroup.add(rectangle);

        rootGroup.operation();
    }
}
