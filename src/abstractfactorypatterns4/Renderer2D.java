package abstractfactorypatterns4;

public class Renderer2D implements ShapeRenderer {
    @Override
    public void render(Shape shape) {
        System.out.println("Rendering in 2D engine");
        shape.draw();
    }
}