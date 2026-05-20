package abstractfactorypatterns;

public class WinCheckbox implements Checkbox {

    @Override
    public void render() {
        System.out.println("Rendering Windows-style Checkbox");
    }
}
