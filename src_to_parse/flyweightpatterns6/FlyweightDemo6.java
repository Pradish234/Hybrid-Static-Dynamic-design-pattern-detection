package flyweightpatterns6;

import java.util.HashMap;
import java.util.Map;

interface Card {
    void show(int number);
}

class SuitCard implements Card {
    private final String suit; // intrinsic

    public SuitCard(String suit) {
        this.suit = suit;
        System.out.println("Creating SuitCard for: " + suit);
    }

    @Override
    public void show(int number) {
        System.out.println("Card: " + number + " of " + suit);
    }
}

class CardFactory {
    private final Map<String, Card> cache = new HashMap<>();

    public Card getCard(String suit) {
        Card c = cache.get(suit);
        if (c == null) {
            c = new SuitCard(suit);
            cache.put(suit, c);
        }
        return c;
    }
}

public class FlyweightDemo6 {
    public static void main(String[] args) {
        CardFactory factory = new CardFactory();

        Card hearts = factory.getCard("Hearts");
        Card heartsAgain = factory.getCard("Hearts");
        Card spades = factory.getCard("Spades");

        hearts.show(10);
        heartsAgain.show(2);
        spades.show(7);
    }
}
