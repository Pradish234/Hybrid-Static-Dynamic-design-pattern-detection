package compositepatterns3;

import java.util.ArrayList;
import java.util.List;

interface Component {
    void operation();
}

class Leaf implements Component {
    private final String employeeName;

    Leaf(String employeeName) {
        this.employeeName = employeeName;
    }

    public void operation() {
        System.out.println("Employee: " + employeeName);
    }
}

class CompositeNode implements Component {
    private final String managerName;
    private final List<Component> reports = new ArrayList<>();

    CompositeNode(String managerName) {
        this.managerName = managerName;
    }

    public void add(Component c) {
        reports.add(c);
    }

    public void operation() {
        System.out.println("Manager: " + managerName);
        for (Component c : reports) {
            c.operation();
        }
    }
}

public class CompositeDemo3 {
    public static void main(String[] args) {
        CompositeNode ceo = new CompositeNode("CEO");
        CompositeNode devManager = new CompositeNode("Dev Manager");
        CompositeNode qaManager = new CompositeNode("QA Manager");

        Leaf dev1 = new Leaf("Developer A");
        Leaf dev2 = new Leaf("Developer B");
        Leaf qa1 = new Leaf("QA Engineer");

        devManager.add(dev1);
        devManager.add(dev2);
        qaManager.add(qa1);

        ceo.add(devManager);
        ceo.add(qaManager);

        ceo.operation();
    }
}
