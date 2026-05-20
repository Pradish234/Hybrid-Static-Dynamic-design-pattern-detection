package adapterpatterns;

public class RectangleAdapter implements ITarget {

    private final LegacyRectangle adaptee;

    public RectangleAdapter(LegacyRectangle adaptee) {
        this.adaptee = adaptee;
    }

    @Override
    public void request(int x1, int y1, int x2, int y2) {
        // convert two-point representation to origin + width/height
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);
        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        adaptee.draw(x, y, width, height);
    }
}
