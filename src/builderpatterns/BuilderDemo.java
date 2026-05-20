package builderpatterns;

public class BuilderDemo {

    public static void main(String[] args) {

        MealBuilder vegBuilder = new VegMealBuilder();
        MealBuilder nonVegBuilder = new NonVegMealBuilder();

        MealDirector director = new MealDirector(vegBuilder);

        System.out.println("=== Veg Meal ===");
        Meal vegMeal = director.constructMeal();
        if (vegMeal != null) {
            vegMeal.showItems();
        }

        System.out.println("\n=== Non-Veg Meal ===");
        director.setBuilder(nonVegBuilder);
        Meal nonVegMeal = director.constructMeal();
        if (nonVegMeal != null) {
            nonVegMeal.showItems();
        }
    }
}
