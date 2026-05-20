package abstractfactorypatterns;

public class MacCheckbox implements Checkbox {

    @Override
    public void render() {
        System.out.println("Rendering Mac-style Checkbox");
    }
}
