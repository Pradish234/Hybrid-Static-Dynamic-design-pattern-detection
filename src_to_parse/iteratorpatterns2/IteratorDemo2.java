package iteratorpatterns2;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class ReverseNameCollection implements MyCollection {

    private final String[] names = {"Red", "Green", "Blue", "Yellow"};

    @Override
    public MyIterator createIterator() {
        return new ReverseNameIterator(names);
    }
}

class ReverseNameIterator implements MyIterator {

    private final String[] items;
    private int position;

    public ReverseNameIterator(String[] items) {
        this.items = items;
        this.position = items.length - 1;
    }

    @Override
    public boolean hasNext() {
        return position >= 0;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return items[position--];
    }
}

public class IteratorDemo2 {

    public static void main(String[] args) {
        MyCollection collection = new ReverseNameCollection();
        MyIterator iterator = collection.createIterator();

        while (iterator.hasNext()) {
            System.out.println("Color: " + iterator.next());
        }
    }
}
