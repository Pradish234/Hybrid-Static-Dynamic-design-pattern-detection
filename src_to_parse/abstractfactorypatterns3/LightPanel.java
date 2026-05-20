package abstractfactorypatterns3;

public class LightPanel implements ThemePanel {
    @Override
    public void show() {
        System.out.println("Showing light theme panel");
    }
}