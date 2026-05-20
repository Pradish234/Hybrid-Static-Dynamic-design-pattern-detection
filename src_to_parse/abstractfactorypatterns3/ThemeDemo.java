package abstractfactorypatterns3;

public class ThemeDemo {

    private static void showUI(ThemeFactory factory) {
        ThemeButton button = factory.createButton();
        ThemePanel panel = factory.createPanel();
        panel.show();
        button.render();
    }

    public static void main(String[] args) {
        ThemeFactory factory = new DarkThemeFactory(); // or LightThemeFactory
        showUI(factory);
    }
}