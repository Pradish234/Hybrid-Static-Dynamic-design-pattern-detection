package flyweightpatterns;

import java.util.HashMap;
import java.util.Map;

public class ShapeFactory {

    private final Map<String, Shape> circleCache = new HashMap<>();

    public Shape getCircle(String color) {
        Shape circle = circleCache.get(color);
        if (circle == null) {
            System.out.println("Creating new Circle of color: " + color);
            circle = new Circle(color);
            circleCache.put(color, circle);
        } else {
            System.out.println("Reusing existing Circle of color: " + color);
        }
        return circle;
    }
}
