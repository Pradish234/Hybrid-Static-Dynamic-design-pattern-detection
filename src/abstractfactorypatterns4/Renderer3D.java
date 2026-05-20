package abstractfactorypatterns4;

public class Renderer3D implements ShapeRenderer {
    @Override
    public void render(Shape shape) {
        System.out.println("Rendering in 3D engine");
        shape.draw();
    }
}