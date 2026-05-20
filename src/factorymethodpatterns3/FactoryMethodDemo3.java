package factorymethodpatterns3;

interface Shape {
    void draw();
}

class Circle implements Shape {
    @Override
    public void draw() {
        System.out.println("Circle: drawing circle");
    }
}

class Rectangle implements Shape {
    @Override
    public void draw() {
        System.out.println("Rectangle: drawing rectangle");
    }
}

abstract class ShapeFactory {
    public abstract Shape createShape();

    public void render() {
        Shape s = createShape();
        s.draw();
    }
}

class CircleFactory extends ShapeFactory {
    @Override
    public Shape createShape() {
        Shape s = new Circle();
        s.draw();
        return s;
    }
}

class RectangleFactory extends ShapeFactory {
    @Override
    public Shape createShape() {
        Shape s = new Rectangle();
        s.draw();
        return s;
    }
}

public class FactoryMethodDemo3 {
    public static void main(String[] args) {
        ShapeFactory circleFactory = new CircleFactory();
        ShapeFactory rectFactory = new RectangleFactory();

        circleFactory.render();
        rectFactory.render();
    }
}
