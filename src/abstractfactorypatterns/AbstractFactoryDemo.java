package abstractfactorypatterns;

public class AbstractFactoryDemo {

    public static void main(String[] args) {

        System.out.println("=== Using Windows UI Factory ===");
        UIFactory winFactory = new WinFactory();
        Application winApp = new Application(winFactory);
        winApp.createUI();
        winApp.render();

        System.out.println("\n=== Using Mac UI Factory ===");
        UIFactory macFactory = new MacFactory();
        Application macApp = new Application(macFactory);
        macApp.createUI();
        macApp.render();
    }
}
