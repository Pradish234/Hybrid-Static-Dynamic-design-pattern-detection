package builderpattern;

public abstract class Burger implements Item {

    @Override
    public String toString() {
        return name() + " : " + price();
    }
}
