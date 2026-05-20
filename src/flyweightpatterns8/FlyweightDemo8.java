package flyweightpatterns8;

import java.util.HashMap;
import java.util.Map;

interface Emoji {
    void print(int count);
}

class HappyEmoji implements Emoji {
    @Override
    public void print(int count) {
        System.out.println("😊 repeated " + count + " times");
    }
}

class SadEmoji implements Emoji {
    @Override
    public void print(int count) {
        System.out.println("☹ repeated " + count + " times");
    }
}

class EmojiFactory {
    private final Map<String, Emoji> cache = new HashMap<>();

    public Emoji getEmoji(String mood) {
        Emoji e = cache.get(mood);
        if (e == null) {
            if ("happy".equals(mood)) {
                e = new HappyEmoji();
            } else {
                e = new SadEmoji();
            }
            cache.put(mood, e);
            System.out.println("Created Emoji: " + mood);
        }
        return e;
    }
}

public class FlyweightDemo8 {
    public static void main(String[] args) {
        EmojiFactory factory = new EmojiFactory();

        Emoji happy1 = factory.getEmoji("happy");
        Emoji happy2 = factory.getEmoji("happy");
        Emoji sad1 = factory.getEmoji("sad");

        happy1.print(3);
        happy2.print(1);
        sad1.print(2);
    }
}
