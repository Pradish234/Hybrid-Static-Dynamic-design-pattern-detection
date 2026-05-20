package singletonpatterns10;

class SimpleCache {

    private static SimpleCache instance;

    private String lastKey;
    private String lastValue;

    private SimpleCache() {
        System.out.println("SimpleCache: constructor called");
    }

    public static SimpleCache getInstance() {
        if (instance == null) {
            instance = new SimpleCache();
        }
        return instance;
    }

    public void put(String key, String value) {
        lastKey = key;
        lastValue = value;
        System.out.println("Cached: " + key + " -> " + value);
    }

    public void printCache() {
        System.out.println("Last entry: " + lastKey + " -> " + lastValue);
    }
}

public class SingletonDemo10 {

    public static void main(String[] args) {
        SimpleCache c1 = SimpleCache.getInstance();
        c1.put("user1", "Pradish");

        SimpleCache c2 = SimpleCache.getInstance();
        c2.printCache();

        System.out.println("Same instance? " + (c1 == c2));
    }
}
