package builderpatterns;

public class MealDirector {

    private MealBuilder builder;

    public MealDirector(MealBuilder builder) {
        this.builder = builder;
    }

    public void setBuilder(MealBuilder builder) {
        this.builder = builder;
    }

    public Meal constructMeal() {
        if (builder == null) {
            System.out.println("No builder set!");
            return null;
        }
        builder.buildBurger();
        builder.buildDrink();
        return builder.getMeal();
    }
}
