package builderpatterns1;

class Meal {
    private String mainItem;
    private String drink;

    public void setMainItem(String mainItem) {
        this.mainItem = mainItem;
    }

    public void setDrink(String drink) {
        this.drink = drink;
    }

    public void show() {
        System.out.println("Meal: " + mainItem + " with " + drink);
    }
}

interface MealBuilder {
    void buildMainItem();
    void buildDrink();
    Meal getResult();
}

class VegMealBuilder implements MealBuilder {
    private Meal meal = new Meal();

    @Override
    public void buildMainItem() {
        meal.setMainItem("Veg Burger");
    }

    @Override
    public void buildDrink() {
        meal.setDrink("Orange Juice");
    }

    @Override
    public Meal getResult() {
        return meal;
    }
}

class MealDirector {
    private final MealBuilder builder;

    public MealDirector(MealBuilder builder) {
        this.builder = builder;
    }

    public void constructMeal() {
        builder.buildMainItem();
        builder.buildDrink();
    }
}

public class BuilderDemo1 {
    public static void main(String[] args) {
        MealBuilder builder = new VegMealBuilder();
        MealDirector director = new MealDirector(builder);

        director.constructMeal();
        Meal meal = builder.getResult();
        meal.show();
    }
}
