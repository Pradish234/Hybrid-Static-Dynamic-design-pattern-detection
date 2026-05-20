package abstractfactorypatterns4;

public class ShapeDemo {
    public static void main(String[] args) {
        ShapeFactory factory = new Shape3DFactory(); // or Shape2DFactory
        Shape shape = factory.createShape();
        ShapeRenderer renderer = factory.createRenderer();
        renderer.render(shape);
    }
}