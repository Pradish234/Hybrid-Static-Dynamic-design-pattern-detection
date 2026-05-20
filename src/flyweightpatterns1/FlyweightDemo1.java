package flyweightpatterns1;

import java.util.HashMap;
import java.util.Map;

interface Shape {
    void draw(int x, int y);
}

class Circle implements Shape {
    private final String color; // intrinsic

    public Circle(String color) {
        this.color = color;
        System.out.println("Creating Circle of color: " + color);
    }

    @Override
    public void draw(int x, int y) {
        System.out.println("Drawing " + color + " circle at (" + x + ", " + y + ")");
    }
}

class ShapeFactory {
    private final Map<String, Shape> cache = new HashMap<>();

    public Shape getCircle(String color) {
        Shape existing = cache.get(color);
        if (existing == null) {
            existing = new Circle(color);   // creation of flyweight
            cache.put(color, existing);     // aggregation into factory map
        }
        return existing;
    }
}

public class FlyweightDemo1 {
    public static void main(String[] args) {
        ShapeFactory factory = new ShapeFactory();

        Shape red1 = factory.getCircle("RED");
        Shape red2 = factory.getCircle("RED");
        Shape blue1 = factory.getCircle("BLUE");

        red1.draw(10, 10);
        red2.draw(20, 20);
        blue1.draw(5, 5);
    }
}
