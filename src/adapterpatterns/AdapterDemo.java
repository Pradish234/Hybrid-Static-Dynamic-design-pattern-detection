package adapterpatterns;

public class AdapterDemo {

    public static void main(String[] args) {

        LegacyRectangle legacyRectangle = new LegacyRectangle();

        ITarget adapter = new RectangleAdapter(legacyRectangle);

        System.out.println("=== Using Adapter with two-point coordinates ===");
        adapter.request(10, 20, 30, 40);

        System.out.println("=== Another rectangle ===");
        adapter.request(5, 5, 25, 15);
    }
}
