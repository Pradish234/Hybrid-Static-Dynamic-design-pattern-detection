package bridgepatterns6;

public class RendererDemo {
    public static void main(String[] args) {
        Shape vectorCircle = new CircleShape(new VectorRenderer(), 5);
        vectorCircle.draw();

        Shape rasterCircle = new CircleShape(new RasterRenderer(), 8);
        rasterCircle.draw();
    }
}