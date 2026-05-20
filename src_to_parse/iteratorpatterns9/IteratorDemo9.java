package iteratorpatterns9;

interface MyIterator {
    boolean hasNext();
    Object next();
}

interface MyCollection {
    MyIterator createIterator();
}

class StudentCollection implements MyCollection {

    private final String[] students = {
            "Arjun", "Meera", "Rahul", "Sneha"
    };

    @Override
    public MyIterator createIterator() {
        return new StudentIterator(students);
    }
}

class StudentIterator implements MyIterator {

    private final String[] students;
    private int index = 0;

    public StudentIterator(String[] students) {
        this.students = students;
    }

    @Override
    public boolean hasNext() {
        return index < students.length;
    }

    @Override
    public Object next() {
        if (!hasNext()) {
            return null;
        }
        return students[index++];
    }
}

public class IteratorDemo9 {

    public static void main(String[] args) {
        MyCollection collection = new StudentCollection();
        MyIterator iterator = collection.createIterator();

        System.out.println("Students:");
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
}
