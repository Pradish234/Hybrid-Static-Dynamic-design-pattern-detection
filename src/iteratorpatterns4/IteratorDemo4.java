package iteratorpatterns4;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class EvenNumberCollection implements MyCollection {

    private final int[] numbers = {1, 2, 3, 4, 5, 6};

    @Override
    public MyIterator createIterator() {
        return new EvenNumberIterator(numbers);
    }
}

class EvenNumberIterator implements MyIterator {

    private final int[] items;
    private int position = 0;

    public EvenNumberIterator(int[] items) {
        this.items = items;
        moveToNextEven();
    }

    private void moveToNextEven() {
        while (position < items.length && items[position] % 2 != 0) {
            position++;
        }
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
        int value = items[position];
        position++;
        moveToNextEven();
        return value;
    }
}

public class IteratorDemo4 {

    public static void main(String[] args) {
        MyCollection collection = new EvenNumberCollection();
        MyIterator iterator = collection.createIterator();

        System.out.println("Even numbers:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
