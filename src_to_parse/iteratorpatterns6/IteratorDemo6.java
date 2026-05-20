package iteratorpatterns6;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class MenuCollection implements MyCollection {

    private final String[] items = {
            "Idli", "Dosa", "Pongal", "Vada"
    };

    @Override
    public MyIterator createIterator() {
        return new MenuIterator(items);
    }
}

class MenuIterator implements MyIterator {

    private final String[] items;
    private int index = 0;

    public MenuIterator(String[] items) {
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

public class IteratorDemo6 {

    public static void main(String[] args) {
        MyCollection menu = new MenuCollection();
        MyIterator iterator = menu.createIterator();

        System.out.println("Menu items:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
