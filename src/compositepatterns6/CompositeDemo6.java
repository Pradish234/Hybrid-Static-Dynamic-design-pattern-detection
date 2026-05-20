package compositepatterns6;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String lesson;

    Leaf(String lesson) {
        this.lesson = lesson;
    }

    public void operation() {
        System.out.println("Lesson: " + lesson);
    }
}

class CompositeNode implements Component {
    private final String moduleName;
    private final List<Component> children = new ArrayList<>();

    CompositeNode(String moduleName) {
        this.moduleName = moduleName;
    }

    public void add(Component c) {
        children.add(c);
    }

    public void operation() {
        System.out.println("Module: " + moduleName);
        for (Component c : children) {
            c.operation();
        }
    }
}

public class CompositeDemo6 {
    public static void main(String[] args) {
        CompositeNode course = new CompositeNode("Software Engineering");
        CompositeNode module1 = new CompositeNode("Design Patterns");
        CompositeNode module2 = new CompositeNode("Testing");

        Leaf lesson1 = new Leaf("Intro to patterns");
        Leaf lesson2 = new Leaf("Composite pattern");
        Leaf lesson3 = new Leaf("Unit testing");

        module1.add(lesson1);
        module1.add(lesson2);
        module2.add(lesson3);

        course.add(module1);
        course.add(module2);

        course.operation();
    }
}
