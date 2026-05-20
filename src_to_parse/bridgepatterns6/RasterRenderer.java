package bridgepatterns6;

public class RasterRenderer implements Renderer {
    @Override
    public void renderCircle(float radius) {
        System.out.println("Drawing pixels for circle radius " + radius);
    }
}