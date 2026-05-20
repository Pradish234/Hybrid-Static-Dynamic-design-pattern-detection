package compositepatterns1;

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
        System.out.println("Leaf: " + name);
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
        System.out.println("Composite: " + name);
        for (Component child : children) {
            child.operation();
        }
    }
}

public class CompositeDemo1 {
    public static void main(String[] args) {
        CompositeNode root = new CompositeNode("root");
        CompositeNode folderA = new CompositeNode("folderA");
        CompositeNode folderB = new CompositeNode("folderB");

        Leaf file1 = new Leaf("file1.txt");
        Leaf file2 = new Leaf("file2.txt");
        Leaf file3 = new Leaf("file3.txt");

        folderA.add(file1);
        folderA.add(file2);
        folderB.add(file3);

        root.add(folderA);
        root.add(folderB);

        root.operation();
    }
}
