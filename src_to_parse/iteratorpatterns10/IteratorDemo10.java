package iteratorpatterns10;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class LogCollection implements MyCollection {

    private final String[] logs = {
            "System started",
            "User logged in",
            "Action performed",
            "System shutting down"
    };

    @Override
    public MyIterator createIterator() {
        return new LogIterator(logs);
    }
}

class LogIterator implements MyIterator {

    private final String[] logs;
    private int index = 0;

    public LogIterator(String[] logs) {
        this.logs = logs;
    }

    @Override
    public boolean hasNext() {
        return index < logs.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return logs[index++];
    }
}

public class IteratorDemo10 {

    public static void main(String[] args) {
        MyCollection collection = new LogCollection();
        MyIterator iterator = collection.createIterator();

        System.out.println("Log entries:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
