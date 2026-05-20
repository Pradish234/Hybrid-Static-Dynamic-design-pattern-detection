package builderpatterns;

public class VegMealBuilder implements MealBuilder {

    private final Meal meal = new Meal();

    @Override
    public void buildBurger() {
        meal.addItem(new VegBurger());
    }

    @Override
    public void buildDrink() {
        meal.addItem(new OrangeJuice());
    }

    @Override
    public Meal getMeal() {
        return meal;
    }
}
