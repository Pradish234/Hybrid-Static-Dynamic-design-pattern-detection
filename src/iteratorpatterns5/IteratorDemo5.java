package iteratorpatterns5;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class BookCollection implements MyCollection {

    private final String[] books = {
            "Design Patterns",
            "Clean Code",
            "Refactoring"
    };

    @Override
    public MyIterator createIterator() {
        return new BookIterator(books);
    }
}

class BookIterator implements MyIterator {

    private final String[] items;
    private int index = 0;

    public BookIterator(String[] items) {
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

public class IteratorDemo5 {

    public static void main(String[] args) {
        MyCollection collection = new BookCollection();
        MyIterator iterator = collection.createIterator();

        System.out.println("Books:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
