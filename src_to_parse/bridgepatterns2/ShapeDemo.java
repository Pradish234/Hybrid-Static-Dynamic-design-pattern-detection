package bridgepatterns2;

public class ShapeDemo {
    public static void main(String[] args) {
        Shape redCircle = new Circle(new RedColor());
        redCircle.draw();

        Shape blueRectangle = new Rectangle(new BlueColor());
        blueRectangle.draw();
    }
}