package flyweightpatterns10;

import java.util.HashMap;
import java.util.Map;

interface ColorSwatch {
    void fill(String componentName);
}

class RedSwatch implements ColorSwatch {
    @Override
    public void fill(String componentName) {
        System.out.println("RedSwatch filling " + componentName);
    }
}

class GreenSwatch implements ColorSwatch {
    @Override
    public void fill(String componentName) {
        System.out.println("GreenSwatch filling " + componentName);
    }
}

class SwatchFactory {
    private final Map<String, ColorSwatch> cache = new HashMap<>();

    public ColorSwatch getSwatch(String color) {
        ColorSwatch s = cache.get(color);
        if (s == null) {
            if ("red".equals(color)) {
                s = new RedSwatch();
            } else {
                s = new GreenSwatch();
            }
            cache.put(color, s);
            System.out.println("Created ColorSwatch: " + color);
        }
        return s;
    }
}

public class FlyweightDemo10 {
    public static void main(String[] args) {
        SwatchFactory factory = new SwatchFactory();

        ColorSwatch red1 = factory.getSwatch("red");
        ColorSwatch red2 = factory.getSwatch("red");
        ColorSwatch green1 = factory.getSwatch("green");

        red1.fill("Button1");
        red2.fill("Label1");
        green1.fill("Panel1");
    }
}
