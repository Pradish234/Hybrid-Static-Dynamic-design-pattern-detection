package bridgepatterns6;

public class CircleShape extends Shape {

    private final float radius;

    public CircleShape(Renderer renderer, float radius) {
        super(renderer);
        this.radius = radius;
    }

    @Override
    public void draw() {
        renderer.renderCircle(radius);
    }
}