package abstractfactorypatterns4;

public class Shape2DFactory implements ShapeFactory {
    @Override
    public Shape createShape() {
        return new Circle2D();
    }

    @Override
    public ShapeRenderer createRenderer() {
        return new Renderer2D();
    }
}