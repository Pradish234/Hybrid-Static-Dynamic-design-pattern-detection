package abstractfactorypatterns1;

public class AbstractFactoryDemo1 {

    private static void renderUI(GUIFactory factory) {
        Button button = factory.createButton();
        Checkbox checkbox = factory.createCheckbox();

        button.click();
        checkbox.check();
    }

    public static void main(String[] args) {
        GUIFactory factory;
        String osName = "Windows"; // change to "Mac" if you want

        if ("Windows".equalsIgnoreCase(osName)) {
            factory = new WinFactory();
        } else {
            factory = new MacFactory();
        }

        renderUI(factory);
    }
}