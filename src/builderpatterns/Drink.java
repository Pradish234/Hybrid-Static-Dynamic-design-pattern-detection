package builderpatterns;

public abstract class Drink implements Item {

    @Override
    public String toString() {
        return name() + " : " + price();
    }
}
