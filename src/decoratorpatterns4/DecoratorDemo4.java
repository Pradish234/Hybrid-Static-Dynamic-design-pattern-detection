package decoratorpatterns4;

interface Shape {
    void draw();
}

class Circle implements Shape {
    public void draw() {
        System.out.println("Drawing circle");
    }
}

abstract class ShapeDecorator implements Shape {
    protected final Shape shape;

    protected ShapeDecorator(Shape shape) {
        this.shape = shape;
    }

    public void draw() {
        shape.draw();
    }
}

class RedBorderDecorator extends ShapeDecorator {
    public RedBorderDecorator(Shape shape) {
        super(shape);
    }

    public void draw() {
        super.draw();
        System.out.println("   + adding red border");
    }
}

class FilledDecorator extends ShapeDecorator {
    public FilledDecorator(Shape shape) {
        super(shape);
    }

    public void draw() {
        super.draw();
        System.out.println("   + filling with color");
    }
}

public class DecoratorDemo4 {
    public static void main(String[] args) {
        Shape circle = new Circle();
        Shape decorated = new RedBorderDecorator(new FilledDecorator(circle));
        decorated.draw();
    }
}
