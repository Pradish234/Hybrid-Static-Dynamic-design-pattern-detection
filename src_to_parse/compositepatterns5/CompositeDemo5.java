package compositepatterns5;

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
        System.out.println("MenuItem: " + name);
    }
}

class CompositeNode implements Component {
    private final String title;
    private final List<Component> items = new ArrayList<>();

    CompositeNode(String title) {
        this.title = title;
    }

    public void add(Component c) {
        items.add(c);
    }

    public void operation() {
        System.out.println("Menu: " + title);
        for (Component c : items) {
            c.operation();
        }
    }
}

public class CompositeDemo5 {
    public static void main(String[] args) {
        CompositeNode fileMenu = new CompositeNode("File");
        CompositeNode editMenu = new CompositeNode("Edit");
        CompositeNode mainMenu = new CompositeNode("MainMenu");

        Leaf newItem = new Leaf("New");
        Leaf openItem = new Leaf("Open");
        Leaf copyItem = new Leaf("Copy");
        Leaf pasteItem = new Leaf("Paste");

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        editMenu.add(copyItem);
        editMenu.add(pasteItem);

        mainMenu.add(fileMenu);
        mainMenu.add(editMenu);

        mainMenu.operation();
    }
}
