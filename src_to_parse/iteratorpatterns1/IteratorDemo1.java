package iteratorpatterns1;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class NameCollection implements MyCollection {

    private final String[] names = {"Alice", "Bob", "Charlie", "Diana"};

    @Override
    public MyIterator createIterator() {
        return new NameIterator(names);
    }
}

class NameIterator implements MyIterator {

    private final String[] items;
    private int position = 0;

    public NameIterator(String[] items) {
        this.items = items;
    }

    @Override
    public boolean hasNext() {
        return position < items.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return items[position++];
    }
}

public class IteratorDemo1 {

    public static void main(String[] args) {
        MyCollection collection = new NameCollection();
        MyIterator iterator = collection.createIterator();

        while (iterator.hasNext()) {
            Object name = iterator.next();
            System.out.println("Name: " + name);
        }
    }
}
