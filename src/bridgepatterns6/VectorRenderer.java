package bridgepatterns6;

public class VectorRenderer implements Renderer {
    @Override
    public void renderCircle(float radius) {
        System.out.println("Drawing vector circle with radius " + radius);
    }
}