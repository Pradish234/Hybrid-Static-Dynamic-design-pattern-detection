package factorymethodpatterns7;

interface Button {
    void render();
}

class WindowsButton implements Button {
    @Override
    public void render() {
        System.out.println("WindowsButton: rendering Windows-style button");
    }
}

class MacButton implements Button {
    @Override
    public void render() {
        System.out.println("MacButton: rendering Mac-style button");
    }
}

abstract class Dialog {
    public abstract Button createButton();

    public void renderWindow() {
        Button okButton = createButton();
        okButton.render();
    }
}

class WindowsDialog extends Dialog {
    @Override
    public Button createButton() {
        Button b = new WindowsButton();
        b.render();
        return b;
    }
}

class MacDialog extends Dialog {
    @Override
    public Button createButton() {
        Button b = new MacButton();
        b.render();
        return b;
    }
}

public class FactoryMethodDemo7 {
    public static void main(String[] args) {
        Dialog dialog = new WindowsDialog();
        dialog.renderWindow();

        dialog = new MacDialog();
        dialog.renderWindow();
    }
}
