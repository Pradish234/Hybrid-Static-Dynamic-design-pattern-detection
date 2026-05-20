package abstractfactorypatterns3;

public class DarkThemeFactory implements ThemeFactory {
    @Override
    public ThemeButton createButton() {
        return new DarkButton();
    }

    @Override
    public ThemePanel createPanel() {
        return new DarkPanel();
    }
}