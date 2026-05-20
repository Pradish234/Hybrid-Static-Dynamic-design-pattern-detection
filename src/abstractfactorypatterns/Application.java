package abstractfactorypatterns;

public class Application {

    private final UIFactory factory;
    private Button button;
    private Checkbox checkbox;

    public Application(UIFactory factory) {
        this.factory = factory;
    }

    public void createUI() {
        button = factory.createButton();
        checkbox = factory.createCheckbox();
    }

    public void render() {
        if (button != null) {
            button.render();
        }
        if (checkbox != null) {
            checkbox.render();
        }
    }
}
