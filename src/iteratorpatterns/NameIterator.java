package iteratorpatterns;

public class NameIterator implements MyIterator {

    private final String[] names;
    private int index = 0;

    public NameIterator(String[] names) {
        this.names = names;
    }

    @Override
    public boolean hasNext() {
        return names != null && index < names.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        String name = names[index];
        index++;
        return name;
    }
}
