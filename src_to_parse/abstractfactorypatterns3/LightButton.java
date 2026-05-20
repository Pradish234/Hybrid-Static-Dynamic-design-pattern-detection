package abstractfactorypatterns3;

public class LightButton implements ThemeButton {
    @Override
    public void render() {
        System.out.println("Rendering light theme button");
    }
}
