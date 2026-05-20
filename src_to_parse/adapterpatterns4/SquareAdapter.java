package adapterpatterns4;

public class SquareAdapter implements ShapeDrawer {

    private final LegacySquare square;

    public SquareAdapter(LegacySquare square) {
        this.square = square;
    }

    @Override
    public void draw(int x, int y, int width, int height) {
        int side = Math.min(width, height);
        int centerX = x + side / 2;
        int centerY = y + side / 2;
        square.drawSquare(centerX, centerY, side);
    }
}