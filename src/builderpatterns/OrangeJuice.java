package builderpatterns;

public class OrangeJuice extends Drink {

    @Override
    public String name() {
        return "Orange Juice";
    }

    @Override
    public float price() {
        return 50.0f;
    }
}
