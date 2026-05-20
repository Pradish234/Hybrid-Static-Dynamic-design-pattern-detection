package iteratorpatterns7;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class CharCollection implements MyCollection {

    private final char[] chars;

    public CharCollection(String word) {
        this.chars = word.toCharArray();
    }

    @Override
    public MyIterator createIterator() {
        return new CharIterator(chars);
    }
}

class CharIterator implements MyIterator {

    private final char[] chars;
    private int index = 0;

    public CharIterator(char[] chars) {
        this.chars = chars;
    }

    @Override
    public boolean hasNext() {
        return index < chars.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return chars[index++];
    }
}

public class IteratorDemo7 {

    public static void main(String[] args) {
        MyCollection chars = new CharCollection("Iterator");
        MyIterator iterator = chars.createIterator();

        System.out.println("Characters:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
