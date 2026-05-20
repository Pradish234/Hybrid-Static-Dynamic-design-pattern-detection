package iteratorpatterns3;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class IntCollection implements MyCollection {

    private final int[] values = {1, 2, 3, 4, 5};

    @Override
    public MyIterator createIterator() {
        return new IntIterator(values);
    }
}

class IntIterator implements MyIterator {

    private final int[] items;
    private int index = 0;

    public IntIterator(int[] items) {
        this.items = items;
    }

    @Override
    public boolean hasNext() {
        return index < items.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return items[index++];
    }
}

public class IteratorDemo3 {

    public static void main(String[] args) {
        MyCollection collection = new IntCollection();
        MyIterator iterator = collection.createIterator();

        System.out.println("Values in collection:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
