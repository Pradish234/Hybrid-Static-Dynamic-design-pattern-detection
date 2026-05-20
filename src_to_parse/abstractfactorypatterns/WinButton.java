package abstractfactorypatterns;

public class WinButton implements Button {

    @Override
    public void render() {
        System.out.println("Rendering Windows-style Button");
    }
}
