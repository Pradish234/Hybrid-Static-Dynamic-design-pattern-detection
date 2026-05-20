package flyweightpatterns5;

import java.util.HashMap;
import java.util.Map;

interface Brush {
    void paint(String shape);
}

class ThickBrush implements Brush {
    private final String color;

    public ThickBrush(String color) {
        this.color = color;
        System.out.println("Creating ThickBrush of color: " + color);
    }

    @Override
    public void paint(String shape) {
        System.out.println("Thick " + color + " brush painting " + shape);
    }
}

class ThinBrush implements Brush {
    private final String color;

    public ThinBrush(String color) {
        this.color = color;
        System.out.println("Creating ThinBrush of color: " + color);
    }

    @Override
    public void paint(String shape) {
        System.out.println("Thin " + color + " brush painting " + shape);
    }
}

class BrushFactory {
    private final Map<String, Brush> cache = new HashMap<>();

    public Brush getBrush(String key) {
        Brush b = cache.get(key);
        if (b == null) {
            if (key.startsWith("thick")) {
                b = new ThickBrush("RED");
            } else {
                b = new ThinBrush("BLUE");
            }
            cache.put(key, b);
            System.out.println("Created Brush for key: " + key);
        }
        return b;
    }
}

public class FlyweightDemo5 {
    public static void main(String[] args) {
        BrushFactory factory = new BrushFactory();

        Brush b1 = factory.getBrush("thick_red");
        Brush b2 = factory.getBrush("thick_red");
        Brush b3 = factory.getBrush("thin_blue");

        b1.paint("circle");
        b2.paint("square");
        b3.paint("triangle");
    }
}
