package iteratorpatterns;

public class NameCollection implements MyCollection {

    private final String[] names;

    public NameCollection(String[] names) {
        this.names = names;
    }

    @Override
    public MyIterator createIterator() {
        return new NameIterator(names);
    }
}
