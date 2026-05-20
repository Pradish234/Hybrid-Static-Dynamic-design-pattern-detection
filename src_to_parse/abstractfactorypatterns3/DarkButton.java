package abstractfactorypatterns3;

public class DarkButton implements ThemeButton {
    @Override
    public void render() {
        System.out.println("Rendering dark theme button");
    }
}