package singletonpatterns5;

class CounterSingleton {

    private static final CounterSingleton INSTANCE = new CounterSingleton();

    private int count = 0;

    private CounterSingleton() {
        System.out.println("CounterSingleton: constructor called");
    }

    public static CounterSingleton getInstance() {
        return INSTANCE;
    }

    public void increment() {
        count++;
        System.out.println("Counter = " + count);
    }
}

public class SingletonDemo5 {

    public static void main(String[] args) {
        CounterSingleton c1 = CounterSingleton.getInstance();
        c1.increment();
        c1.increment();

        CounterSingleton c2 = CounterSingleton.getInstance();
        c2.increment();

        System.out.println("Same instance? " + (c1 == c2));
    }
}
