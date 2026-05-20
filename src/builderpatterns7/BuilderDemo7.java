package builderpatterns7;

class Sandwich {
    private String bread;
    private String filling;

    public void setBread(String bread) {
        this.bread = bread;
    }

    public void setFilling(String filling) {
        this.filling = filling;
    }

    public void describe() {
        System.out.println("Sandwich: " + bread + " with " + filling);
    }
}

interface SandwichBuilder {
    void buildBread();
    void buildFilling();
    Sandwich getResult();
}

class ChickenSandwichBuilder implements SandwichBuilder {
    private Sandwich sandwich = new Sandwich();

    public void buildBread() {
        sandwich.setBread("Whole wheat");
    }

    public void buildFilling() {
        sandwich.setFilling("Grilled chicken");
    }

    public Sandwich getResult() {
        return sandwich;
    }
}

class SandwichDirector {
    private final SandwichBuilder builder;

    public SandwichDirector(SandwichBuilder builder) {
        this.builder = builder;
    }

    public void makeSandwich() {
        builder.buildBread();
        builder.buildFilling();
    }
}

public class BuilderDemo7 {
    public static void main(String[] args) {
        SandwichBuilder builder = new ChickenSandwichBuilder();
        SandwichDirector director = new SandwichDirector(builder);

        director.makeSandwich();
        Sandwich sandwich = builder.getResult();
        sandwich.describe();
    }
}
