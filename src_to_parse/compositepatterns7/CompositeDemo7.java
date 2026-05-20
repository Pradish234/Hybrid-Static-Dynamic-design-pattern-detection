package compositepatterns7;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String fileName;

    Leaf(String fileName) {
        this.fileName = fileName;
    }

    public void operation() {
        System.out.println("File: " + fileName);
    }
}

class CompositeNode implements Component {
    private final String dirName;
    private final List<Component> children = new ArrayList<>();

    CompositeNode(String dirName) {
        this.dirName = dirName;
    }

    public void add(Component c) {
        children.add(c);
    }

    public void operation() {
        System.out.println("Directory: " + dirName);
        for (Component c : children) {
            c.operation();
        }
    }
}

public class CompositeDemo7 {
    public static void main(String[] args) {
        CompositeNode root = new CompositeNode("C:/");
        CompositeNode users = new CompositeNode("Users");
        CompositeNode pradish = new CompositeNode("Pradish");

        Leaf doc = new Leaf("report.docx");
        Leaf img = new Leaf("photo.png");

        pradish.add(doc);
        pradish.add(img);
        users.add(pradish);
        root.add(users);

        root.operation();
    }
}
