package abstractfactorypatterns3;

public interface ThemeFactory {
    ThemeButton createButton();
    ThemePanel createPanel();
}