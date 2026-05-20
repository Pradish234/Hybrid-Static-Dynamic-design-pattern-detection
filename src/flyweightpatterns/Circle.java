package flyweightpatterns;

public class Circle implements Shape {

    private final String color;  // intrinsic state, shared

    public Circle(String color) {
        this.color = color;
    }

    @Override
    public void draw(int x, int y, int radius) {
        System.out.println("Circle: color=" + color +
                ", x=" + x + ", y=" + y + ", radius=" + radius);
    }

    public String getColor() {
        return color;
    }
}
