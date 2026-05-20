package flyweightpatterns9;

import java.util.HashMap;
import java.util.Map;

interface Font {
    void apply(String text);
}

class BoldFont implements Font {
    @Override
    public void apply(String text) {
        System.out.println("Bold: " + text);
    }
}

class ItalicFont implements Font {
    @Override
    public void apply(String text) {
        System.out.println("Italic: " + text);
    }
}

class FontFactory {
    private final Map<String, Font> cache = new HashMap<>();

    public Font getFont(String style) {
        Font f = cache.get(style);
        if (f == null) {
            if ("bold".equals(style)) {
                f = new BoldFont();
            } else {
                f = new ItalicFont();
            }
            cache.put(style, f);
            System.out.println("Created Font style: " + style);
        }
        return f;
    }
}

public class FlyweightDemo9 {
    public static void main(String[] args) {
        FontFactory factory = new FontFactory();

        Font bold1 = factory.getFont("bold");
        Font bold2 = factory.getFont("bold");
        Font italic1 = factory.getFont("italic");

        bold1.apply("Hello");
        bold2.apply("World");
        italic1.apply("Flyweight");
    }
}
