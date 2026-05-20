package adapterpatterns4;

public class RectangleDrawer implements ShapeDrawer {
    @Override
    public void draw(int x, int y, int width, int height) {
        System.out.println("Drawing normal rectangle at " + x + "," + y);
    }
}