package flyweightpatterns4;

import java.util.HashMap;
import java.util.Map;

interface Glyph {
    void draw(int x, int y);
}

class CharacterGlyph implements Glyph {
    private final char value;

    public CharacterGlyph(char value) {
        this.value = value;
        System.out.println("Creating glyph for: " + value);
    }

    @Override
    public void draw(int x, int y) {
        System.out.println("Drawing '" + value + "' at (" + x + ", " + y + ")");
    }
}

class GlyphFactory {
    private final Map<Character, Glyph> cache = new HashMap<>();

    public Glyph getGlyph(char c) {
        Glyph g = cache.get(c);
        if (g == null) {
            g = new CharacterGlyph(c);
            cache.put(c, g);
        }
        return g;
    }
}

public class FlyweightDemo4 {
    public static void main(String[] args) {
        GlyphFactory factory = new GlyphFactory();

        Glyph gA1 = factory.getGlyph('A');
        Glyph gA2 = factory.getGlyph('A');
        Glyph gB1 = factory.getGlyph('B');

        gA1.draw(0, 0);
        gA2.draw(1, 0);
        gB1.draw(2, 0);
    }
}
