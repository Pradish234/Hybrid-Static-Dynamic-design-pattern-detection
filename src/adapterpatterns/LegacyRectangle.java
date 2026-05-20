package adapterpatterns;

public class LegacyRectangle {

    public void draw(int x, int y, int width, int height) {
        System.out.println("Drawing legacy rectangle at (" + x + ", " + y +
                "), width=" + width + ", height=" + height);
    }
}
