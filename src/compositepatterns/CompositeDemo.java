package compositepatterns;

public class CompositeDemo {

    public static void main(String[] args) {

        // Create leaves
        Component leaf1 = new Leaf("File A");
        Component leaf2 = new Leaf("File B");
        Component leaf3 = new Leaf("File C");

        // Create composite folders
        CompositeNode folder1 = new CompositeNode("Folder 1");
        CompositeNode folder2 = new CompositeNode("Folder 2");
        CompositeNode root    = new CompositeNode("Root");

        // Build tree
        folder1.add(leaf1);
        folder1.add(leaf2);

        folder2.add(leaf3);

        root.add(folder1);
        root.add(folder2);

        System.out.println("=== Composite Structure Operation ===");
        root.operation();
    }
}
