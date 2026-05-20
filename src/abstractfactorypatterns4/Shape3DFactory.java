package abstractfactorypatterns4;

public class Shape3DFactory implements ShapeFactory {
    @Override
    public Shape createShape() {
        return new Circle3D();
    }

    @Override
    public ShapeRenderer createRenderer() {
        return new Renderer3D();
    }
}