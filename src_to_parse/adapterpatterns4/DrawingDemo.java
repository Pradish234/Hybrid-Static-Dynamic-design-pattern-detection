package adapterpatterns4;

public class DrawingDemo {
    public static void main(String[] args) {
        ShapeDrawer rect = new RectangleDrawer();
        rect.draw(0, 0, 10, 5);

        ShapeDrawer square = new SquareAdapter(new LegacySquare());
        square.draw(10, 10, 8, 8);
    }
}