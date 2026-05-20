package abstractfactorypatterns3;

public class DarkPanel implements ThemePanel {
    @Override
    public void show() {
        System.out.println("Showing dark theme panel");
    }
}