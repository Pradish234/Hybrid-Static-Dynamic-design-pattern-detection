package iteratorpatterns;

public class IteratorDemo {

    public static void main(String[] args) {

        String[] names = { "Alice", "Bob", "Charlie", "Diana" };

        MyCollection collection = new NameCollection(names);
        MyIterator iterator = collection.createIterator();

        System.out.println("=== Iterating over names ===");
        while (iterator.hasNext()) {
            Object name = iterator.next();
            System.out.println("Name: " + name);
        }
    }
}
