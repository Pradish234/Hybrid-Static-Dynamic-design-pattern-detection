package builderpatterns6;

class Smartphone {
    private String screen;
    private String battery;

    public void setScreen(String screen) {
        this.screen = screen;
    }

    public void setBattery(String battery) {
        this.battery = battery;
    }

    public void specs() {
        System.out.println("Smartphone with " + screen + " screen and " + battery + " battery.");
    }
}

interface SmartphoneBuilder {
    void buildScreen();
    void buildBattery();
    Smartphone getResult();
}

class BudgetPhoneBuilder implements SmartphoneBuilder {
    private Smartphone phone = new Smartphone();

    public void buildScreen() {
        phone.setScreen("6.1 inch LCD");
    }

    public void buildBattery() {
        phone.setBattery("4000mAh");
    }

    public Smartphone getResult() {
        return phone;
    }
}

class SmartphoneDirector {
    private final SmartphoneBuilder builder;

    public SmartphoneDirector(SmartphoneBuilder builder) {
        this.builder = builder;
    }

    public void assemblePhone() {
        builder.buildScreen();
        builder.buildBattery();
    }
}

public class BuilderDemo6 {
    public static void main(String[] args) {
        SmartphoneBuilder builder = new BudgetPhoneBuilder();
        SmartphoneDirector director = new SmartphoneDirector(builder);

        director.assemblePhone();
        Smartphone phone = builder.getResult();
        phone.specs();
    }
}
