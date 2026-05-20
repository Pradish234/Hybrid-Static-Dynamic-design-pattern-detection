package flyweightpatterns;

import java.util.Random;

public class FlyweightDemo {

    private static final String[] COLORS = { "Red", "Green", "Blue" };

    public static void main(String[] args) {

        ShapeFactory factory = new ShapeFactory();
        Random random = new Random();

        System.out.println("=== Drawing random circles with shared colors ===");

        for (int i = 0; i < 6; i++) {
            String color = COLORS[random.nextInt(COLORS.length)];
            int x = random.nextInt(100);
            int y = random.nextInt(100);
            int radius = 10 + random.nextInt(10);

            Shape circle = factory.getCircle(color);
            circle.draw(x, y, radius);
        }
    }
}
