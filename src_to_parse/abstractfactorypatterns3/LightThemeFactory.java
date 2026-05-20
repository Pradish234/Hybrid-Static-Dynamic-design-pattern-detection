package abstractfactorypatterns3;

public class LightThemeFactory implements ThemeFactory {
    @Override
    public ThemeButton createButton() {
        return new LightButton();
    }

    @Override
    public ThemePanel createPanel() {
        return new LightPanel();
    }
}