package adapterpatterns4;

public class LegacySquare {
    public void drawSquare(int centerX, int centerY, int side) {
        System.out.println("Drawing legacy square at center " + centerX + "," +
                           centerY + " with side " + side);
    }
}